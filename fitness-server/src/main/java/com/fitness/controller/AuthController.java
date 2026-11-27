package com.fitness.controller;

import com.fitness.common.R;
import com.fitness.dto.AdminLoginDTO;
import com.fitness.dto.ChangePasswordDTO;
import com.fitness.dto.WxBindDTO;
import com.fitness.dto.WxLoginDTO;
import com.fitness.service.AuthService;
import com.fitness.vo.LoginVO;
import com.fitness.vo.UserInfoVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 认证接口（#1–#6）
 */
@Tag(name = "认证")
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @Operation(summary = "#1 微信小程序登录（code 换 openid）")
    @PostMapping("/wx-login")
    public R<LoginVO> wxLogin(@Valid @RequestBody WxLoginDTO dto) {
        return R.ok(authService.wxLogin(dto));
    }

    @Operation(summary = "#2 学生绑定（学号 + 姓名直接绑定并签发 Token）")
    @PostMapping("/wx-bind")
    public R<LoginVO> wxBind(@Valid @RequestBody WxBindDTO dto) {
        return R.ok("绑定成功", authService.wxBind(dto));
    }

    @Operation(summary = "#3 教师登录（IP + 账号双维度防爆破）")
    @PostMapping("/admin/login")
    public R<LoginVO> adminLogin(@Valid @RequestBody AdminLoginDTO dto, HttpServletRequest request) {
        return R.ok(authService.adminLogin(dto, resolveIp(request)));
    }

    @Operation(summary = "#4 退出登录（Token 版本号自增）")
    @PostMapping("/logout")
    public R<Void> logout() {
        authService.logout();
        return R.ok();
    }

    @Operation(summary = "#5 修改密码（校验旧密码，旧 Token 失效）")
    @PostMapping("/change-password")
    public R<Void> changePassword(@Valid @RequestBody ChangePasswordDTO dto) {
        authService.changePassword(dto);
        return R.ok();
    }

    @Operation(summary = "#6 当前登录用户信息")
    @GetMapping("/me")
    public R<UserInfoVO> me() {
        return R.ok(authService.currentUser());
    }

    /**
     * 获取客户端 IP：优先取 X-Forwarded-For 的第一个非 unknown 地址
     */
    private String resolveIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            for (String part : forwarded.split(",")) {
                String ip = part.trim();
                if (!ip.isEmpty() && !"unknown".equalsIgnoreCase(ip)) {
                    return ip;
                }
            }
        }
        String realIp = request.getHeader("X-Real-IP");
        if (realIp != null && !realIp.isBlank()) {
            return realIp.trim();
        }
        return request.getRemoteAddr();
    }
}
