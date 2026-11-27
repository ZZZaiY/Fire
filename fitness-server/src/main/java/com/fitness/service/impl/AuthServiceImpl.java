package com.fitness.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fitness.common.BusinessException;
import com.fitness.common.ResultCode;
import com.fitness.dto.AdminLoginDTO;
import com.fitness.dto.ChangePasswordDTO;
import com.fitness.dto.WxBindDTO;
import com.fitness.dto.WxLoginDTO;
import com.fitness.entity.Admin;
import com.fitness.entity.Student;
import com.fitness.mapper.AdminMapper;
import com.fitness.mapper.StudentMapper;
import com.fitness.service.AuthService;
import com.fitness.util.JwtUtil;
import com.fitness.util.RedisKeyUtil;
import com.fitness.util.UserContext;
import com.fitness.util.WxApiUtil;
import com.fitness.vo.LoginVO;
import com.fitness.vo.UserInfoVO;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;

/**
 * 认证服务实现。
 * 安全要点：BCrypt 校验、IP+账号双维度防爆破、Token 版本号失效、session_key 不落库。
 */
@Service
public class AuthServiceImpl implements AuthService {

    /** IP 维度：1 分钟 10 次失败 */
    private static final int IP_FAIL_LIMIT = 10;
    private static final Duration IP_FAIL_TTL = Duration.ofMinutes(1);
    /** 账号维度：10 分钟 5 次失败 */
    private static final int USER_FAIL_LIMIT = 5;
    private static final Duration USER_FAIL_TTL = Duration.ofMinutes(10);

    private static final String ROLE_STUDENT = "STUDENT";
    private static final String ROLE_TEACHER = "TEACHER";

    private final StudentMapper studentMapper;
    private final AdminMapper adminMapper;
    private final JwtUtil jwtUtil;
    private final StringRedisTemplate redisTemplate;
    private final WxApiUtil wxApiUtil;
    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public AuthServiceImpl(StudentMapper studentMapper, AdminMapper adminMapper, JwtUtil jwtUtil,
                           StringRedisTemplate redisTemplate, WxApiUtil wxApiUtil) {
        this.studentMapper = studentMapper;
        this.adminMapper = adminMapper;
        this.jwtUtil = jwtUtil;
        this.redisTemplate = redisTemplate;
        this.wxApiUtil = wxApiUtil;
    }

    @Override
    public LoginVO wxLogin(WxLoginDTO dto) {
        String openid = wxApiUtil.getOpenid(dto.getCode());
        Student student = studentMapper.selectOne(new LambdaQueryWrapper<Student>()
                .eq(Student::getOpenid, openid));
        if (student == null) {
            // 未绑定：返回 needBind=true，前端跳转绑定页
            LoginVO vo = new LoginVO();
            vo.setRole(ROLE_STUDENT);
            vo.setNeedBind(true);
            return vo;
        }
        if (student.getStatus() == null || student.getStatus() != 1) {
            throw new BusinessException(ResultCode.FORBIDDEN, "账号已停用，请联系教师");
        }
        return issueStudentToken(student);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public LoginVO wxBind(WxBindDTO dto) {
        String openid = wxApiUtil.getOpenid(dto.getCode());

        Student bound = studentMapper.selectOne(new LambdaQueryWrapper<Student>()
                .eq(Student::getOpenid, openid));
        if (bound != null) {
            // 已绑定的微信直接登录
            return issueStudentToken(bound);
        }

        Student student = studentMapper.selectOne(new LambdaQueryWrapper<Student>()
                .eq(Student::getStudentNo, dto.getStudentNo().trim()));
        if (student == null || !student.getName().equals(dto.getName().trim())) {
            throw new BusinessException("学号与姓名不匹配");
        }
        if (student.getStatus() == null || student.getStatus() != 1) {
            throw new BusinessException(ResultCode.FORBIDDEN, "账号已停用，请联系教师");
        }
        if (student.getOpenid() != null && !student.getOpenid().isBlank()) {
            throw new BusinessException("该学号已被其他微信绑定，请联系教师解绑");
        }

        // 简化绑定：匹配成功直接写入 openid，不做审核状态
        student.setOpenid(openid);
        studentMapper.updateById(student);
        return issueStudentToken(student);
    }

    @Override
    public LoginVO adminLogin(AdminLoginDTO dto, String ip) {
        String username = dto.getUsername().trim();

        // 1. 先检查 IP 维度，再检查账号维度
        checkLimit(RedisKeyUtil.loginFailIp(ip), IP_FAIL_LIMIT,
                ResultCode.TOO_MANY_REQUESTS, "操作过于频繁，请稍后再试");
        checkLimit(RedisKeyUtil.loginFailUser(username), USER_FAIL_LIMIT,
                ResultCode.LOCKED, "账号已锁定，请 10 分钟后再试");

        Admin admin = adminMapper.selectOne(new LambdaQueryWrapper<Admin>()
                .eq(Admin::getUsername, username));
        if (admin == null || !passwordEncoder.matches(dto.getPassword(), admin.getPassword())) {
            // 失败：两个维度的计数都 +1
            recordFail(RedisKeyUtil.loginFailIp(ip), IP_FAIL_TTL);
            recordFail(RedisKeyUtil.loginFailUser(username), USER_FAIL_TTL);
            throw new BusinessException("用户名或密码错误");
        }
        if (admin.getStatus() == null || admin.getStatus() != 1) {
            throw new BusinessException(ResultCode.FORBIDDEN, "账号已停用");
        }

        // 成功：只删除账号维度计数，IP 计数保留至自然过期
        redisTemplate.delete(RedisKeyUtil.loginFailUser(username));

        LoginVO vo = new LoginVO();
        vo.setUserId(admin.getId());
        vo.setRole(ROLE_TEACHER);
        vo.setName(admin.getRealName());
        vo.setToken(issueToken(admin.getId(), ROLE_TEACHER));
        vo.setExpiresIn(jwtUtil.getExpireMs());
        return vo;
    }

    @Override
    public void logout() {
        Long userId = UserContext.getUserId();
        String role = UserContext.getRole();
        if (userId == null || role == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED, "未登录");
        }
        // 版本号自增，使旧 Token 立即失效
        String key = RedisKeyUtil.tokenVer(role, userId);
        Long value = redisTemplate.opsForValue().increment(key);
        // 若 key 原本不存在（异常场景），increment 返回 1，此时再 +1 保证旧版本 1 失效
        if (value != null && value == 1L) {
            redisTemplate.opsForValue().increment(key);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void changePassword(ChangePasswordDTO dto) {
        if (!ROLE_TEACHER.equals(UserContext.getRole())) {
            throw new BusinessException(ResultCode.FORBIDDEN, "仅教师账号支持修改密码");
        }
        Admin admin = adminMapper.selectById(UserContext.getUserId());
        if (admin == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "账号不存在");
        }
        if (!passwordEncoder.matches(dto.getOldPassword(), admin.getPassword())) {
            throw new BusinessException("旧密码错误");
        }
        admin.setPassword(passwordEncoder.encode(dto.getNewPassword()));
        adminMapper.updateById(admin);
        // 改密后旧 Token 全部失效
        redisTemplate.opsForValue().increment(RedisKeyUtil.tokenVer(ROLE_TEACHER, admin.getId()));
    }

    @Override
    public UserInfoVO currentUser() {
        Long userId = UserContext.getUserId();
        String role = UserContext.getRole();
        UserInfoVO vo = new UserInfoVO();
        vo.setUserId(userId);
        vo.setRole(role);
        if (ROLE_TEACHER.equals(role)) {
            Admin admin = adminMapper.selectById(userId);
            if (admin == null) {
                throw new BusinessException(ResultCode.UNAUTHORIZED, "账号不存在");
            }
            vo.setName(admin.getRealName());
            vo.setUsername(admin.getUsername());
            vo.setPhone(admin.getPhone());
            vo.setStatus(admin.getStatus());
            return vo;
        }
        Student student = studentMapper.selectById(userId);
        if (student == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED, "学生不存在");
        }
        vo.setName(student.getName());
        vo.setStudentNo(student.getStudentNo());
        vo.setGender(student.getGender());
        vo.setGrade(student.getGrade());
        vo.setClassName(student.getClassName());
        vo.setCollege(student.getCollege());
        vo.setAvatar(student.getAvatar());
        vo.setStatus(student.getStatus());
        return vo;
    }

    private LoginVO issueStudentToken(Student student) {
        LoginVO vo = new LoginVO();
        vo.setToken(issueToken(student.getId(), ROLE_STUDENT));
        vo.setExpiresIn(jwtUtil.getExpireMs());
        vo.setUserId(student.getId());
        vo.setRole(ROLE_STUDENT);
        vo.setName(student.getName());
        vo.setStudentNo(student.getStudentNo());
        vo.setAvatar(student.getAvatar());
        vo.setGrade(student.getGrade());
        vo.setClassName(student.getClassName());
        vo.setNeedBind(false);
        return vo;
    }

    /**
     * 签发 Token：首次登录初始化版本号为 1，之后沿用 Redis 中的当前版本号
     */
    private String issueToken(Long userId, String role) {
        String key = RedisKeyUtil.tokenVer(role, userId);
        redisTemplate.opsForValue().setIfAbsent(key, "1");
        String ver = redisTemplate.opsForValue().get(key);
        int version = ver == null ? 1 : Integer.parseInt(ver);
        return jwtUtil.createToken(userId, role, version);
    }

    private void checkLimit(String key, int limit, ResultCode code, String msg) {
        String value = redisTemplate.opsForValue().get(key);
        if (value != null && Integer.parseInt(value) >= limit) {
            throw new BusinessException(code, msg);
        }
    }

    /**
     * 失败计数：首次失败时设置 TTL，避免每次失败都重置窗口
     */
    private void recordFail(String key, Duration ttl) {
        Long count = redisTemplate.opsForValue().increment(key);
        if (count != null && count == 1L) {
            redisTemplate.expire(key, ttl);
        }
    }
}
