package com.fitness.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fitness.common.BusinessException;
import com.fitness.common.PageResult;
import com.fitness.common.ResultCode;
import com.fitness.dto.ClockDTO;
import com.fitness.entity.ActionPlan;
import com.fitness.entity.ClockRecord;
import com.fitness.entity.Student;
import com.fitness.mapper.ActionPlanMapper;
import com.fitness.mapper.ClockRecordMapper;
import com.fitness.mapper.StudentMapper;
import com.fitness.service.ClockService;
import com.fitness.util.RedisKeyUtil;
import com.fitness.vo.AdminClockStatVO;
import com.fitness.vo.AdminClockVO;
import com.fitness.vo.ClassClockStatVO;
import com.fitness.vo.ClockRecordVO;
import com.fitness.vo.ClockStatVO;
import com.fitness.vo.DailyTrendVO;
import com.fitness.vo.PlanDistributionVO;
import org.springframework.beans.BeanUtils;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 打卡服务实现。
 * 幂等（执行书 6.6）：前端防抖 + Redis SETNX（10 秒锁）+ 唯一索引 uk_student_plan_date 兜底。
 */
@Service
public class ClockServiceImpl implements ClockService {

    private static final Duration LOCK_TTL = Duration.ofSeconds(10);

    private final ClockRecordMapper clockRecordMapper;
    private final StudentMapper studentMapper;
    private final ActionPlanMapper actionPlanMapper;
    private final StringRedisTemplate redisTemplate;

    public ClockServiceImpl(ClockRecordMapper clockRecordMapper, StudentMapper studentMapper,
                            ActionPlanMapper actionPlanMapper, StringRedisTemplate redisTemplate) {
        this.clockRecordMapper = clockRecordMapper;
        this.studentMapper = studentMapper;
        this.actionPlanMapper = actionPlanMapper;
        this.redisTemplate = redisTemplate;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ClockRecordVO clock(Long studentId, ClockDTO dto) {
        LocalDate clockDate = dto.getClockDate() == null ? LocalDate.now() : dto.getClockDate();
        if (clockDate.isAfter(LocalDate.now())) {
            throw new BusinessException("打卡日期不能晚于今天");
        }
        ActionPlan plan = actionPlanMapper.selectById(dto.getPlanId());
        if (plan == null) {
            throw new BusinessException("运动方案不存在");
        }
        if (plan.getStatus() != null && plan.getStatus() != 1) {
            throw new BusinessException("该运动方案已停用");
        }

        // 第一道防线：SETNX 抢占 10 秒锁，拦截同一学生同一方案同一日期的并发/重复提交
        String lockKey = RedisKeyUtil.clockLock(studentId, dto.getPlanId(), clockDate);
        Boolean locked = redisTemplate.opsForValue().setIfAbsent(lockKey, "1", LOCK_TTL);
        if (!Boolean.TRUE.equals(locked)) {
            throw new BusinessException("请勿重复提交，请稍后再试");
        }
        try {
            ClockRecord record = new ClockRecord();
            record.setStudentId(studentId);
            record.setPlanId(dto.getPlanId());
            record.setClockDate(clockDate);
            record.setDuration(dto.getDuration());
            record.setFeeling(dto.getFeeling());
            record.setContent(dto.getContent());
            try {
                // 第二道防线：唯一索引兜底，重复时数据库抛 DuplicateKeyException
                clockRecordMapper.insert(record);
            } catch (DuplicateKeyException e) {
                throw new BusinessException("今日已打卡该方案，请勿重复打卡");
            }
            ClockRecordVO vo = new ClockRecordVO();
            BeanUtils.copyProperties(record, vo);
            vo.setPlanTitle(plan.getTitle());
            return vo;
        } finally {
            // 无论成功失败都释放锁，失败场景（如重复打卡）不影响后续查询
            redisTemplate.delete(lockKey);
        }
    }

    @Override
    public PageResult<ClockRecordVO> pageRecords(Long studentId, LocalDate startDate, LocalDate endDate,
                                                 long pageNum, long pageSize) {
        Page<ClockRecord> page = clockRecordMapper.selectPage(new Page<>(pageNum, pageSize),
                new LambdaQueryWrapper<ClockRecord>()
                        .eq(ClockRecord::getStudentId, studentId)
                        .ge(startDate != null, ClockRecord::getClockDate, startDate)
                        .le(endDate != null, ClockRecord::getClockDate, endDate)
                        .orderByDesc(ClockRecord::getClockDate)
                        .orderByDesc(ClockRecord::getId));
        Map<Long, String> planTitles = planTitleMap(page.getRecords().stream()
                .map(ClockRecord::getPlanId).distinct().toList());
        List<ClockRecordVO> list = page.getRecords().stream().map(record -> {
            ClockRecordVO vo = new ClockRecordVO();
            BeanUtils.copyProperties(record, vo);
            vo.setPlanTitle(planTitles.get(record.getPlanId()));
            return vo;
        }).toList();
        return PageResult.of(list, page.getTotal(), page.getCurrent(), page.getSize());
    }

    @Override
    public ClockStatVO stat(Long studentId) {
        List<ClockRecord> records = clockRecordMapper.selectList(new LambdaQueryWrapper<ClockRecord>()
                .eq(ClockRecord::getStudentId, studentId));
        ClockStatVO vo = new ClockStatVO();
        if (records.isEmpty()) {
            vo.setContinuousDays(0);
            return vo;
        }
        LocalDate today = LocalDate.now();
        LocalDate weekStart = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        LocalDate monthStart = today.withDayOfMonth(1);

        long totalDuration = 0;
        long weekCount = 0;
        long monthCount = 0;
        Set<LocalDate> days = new HashSet<>();
        for (ClockRecord record : records) {
            LocalDate date = record.getClockDate();
            days.add(date);
            if (record.getDuration() != null) {
                totalDuration += record.getDuration();
            }
            if (!date.isBefore(weekStart)) {
                weekCount++;
            }
            if (!date.isBefore(monthStart)) {
                monthCount++;
            }
        }
        List<LocalDate> sortedDays = new ArrayList<>(days);
        sortedDays.sort(Comparator.reverseOrder());
        vo.setTotalDays(days.size());
        vo.setTotalCount(records.size());
        vo.setTotalDuration(totalDuration);
        vo.setWeekCount(weekCount);
        vo.setMonthCount(monthCount);
        vo.setLastClockDate(sortedDays.get(0));
        vo.setContinuousDays(continuousDays(days, today));
        return vo;
    }

    @Override
    public PageResult<AdminClockVO> adminPage(String keyword, String studentNo, String className, LocalDate startDate,
                                              LocalDate endDate, long pageNum, long pageSize) {
        // 先按关键字（学号/姓名）/学号/班级解析学生范围，再分页查询打卡记录
        String kw = keyword == null ? "" : keyword.trim();
        boolean hasFilter = !kw.isEmpty()
                || (studentNo != null && !studentNo.isBlank())
                || (className != null && !className.isBlank());
        List<Student> students = studentMapper.selectList(new LambdaQueryWrapper<Student>()
                .and(!kw.isEmpty(), w -> w.like(Student::getStudentNo, kw).or().like(Student::getName, kw))
                .eq(studentNo != null && !studentNo.isBlank(), Student::getStudentNo,
                        studentNo == null ? null : studentNo.trim())
                .eq(className != null && !className.isBlank(), Student::getClassName,
                        className == null ? null : className.trim()));
        if (hasFilter && students.isEmpty()) {
            return PageResult.of(List.of(), 0, pageNum, pageSize);
        }
        List<Long> studentIds = students.stream().map(Student::getId).toList();

        Page<ClockRecord> page = clockRecordMapper.selectPage(new Page<>(pageNum, pageSize),
                new LambdaQueryWrapper<ClockRecord>()
                        .in(hasFilter, ClockRecord::getStudentId, studentIds)
                        .ge(startDate != null, ClockRecord::getClockDate, startDate)
                        .le(endDate != null, ClockRecord::getClockDate, endDate)
                        .orderByDesc(ClockRecord::getClockDate)
                        .orderByDesc(ClockRecord::getId));

        Set<Long> ids = page.getRecords().stream().map(ClockRecord::getStudentId).collect(Collectors.toSet());
        Map<Long, Student> studentMap = ids.isEmpty() ? Map.of()
                : studentMapper.selectBatchIds(ids).stream()
                .collect(Collectors.toMap(Student::getId, Function.identity()));
        Map<Long, String> planTitles = planTitleMap(page.getRecords().stream()
                .map(ClockRecord::getPlanId).distinct().toList());

        List<AdminClockVO> list = page.getRecords().stream().map(record -> {
            AdminClockVO vo = new AdminClockVO();
            BeanUtils.copyProperties(record, vo);
            vo.setPlanTitle(planTitles.get(record.getPlanId()));
            Student student = studentMap.get(record.getStudentId());
            vo.setStudentId(record.getStudentId());
            if (student != null) {
                vo.setStudentNo(student.getStudentNo());
                vo.setName(student.getName());
                vo.setClassName(student.getClassName());
            }
            return vo;
        }).toList();
        return PageResult.of(list, page.getTotal(), page.getCurrent(), page.getSize());
    }

    @Override
    public AdminClockStatVO adminStat() {
        List<ClockRecord> records = clockRecordMapper.selectList(new LambdaQueryWrapper<>());
        AdminClockStatVO vo = new AdminClockStatVO();
        vo.setTotalRecords(records.size());
        LocalDate today = LocalDate.now();

        // 最近 7 天打卡趋势（含今天，升序；无记录补 0）
        Map<LocalDate, Long> dailyCount = records.stream()
                .collect(Collectors.groupingBy(ClockRecord::getClockDate, Collectors.counting()));
        List<DailyTrendVO> dailyTrend = new ArrayList<>();
        for (int i = 6; i >= 0; i--) {
            LocalDate date = today.minusDays(i);
            dailyTrend.add(new DailyTrendVO(date, dailyCount.getOrDefault(date, 0L)));
        }
        vo.setDailyTrend(dailyTrend);

        // 方案维度打卡分布（按次数降序）
        Map<Long, Long> planCount = records.stream()
                .collect(Collectors.groupingBy(ClockRecord::getPlanId, Collectors.counting()));
        Map<Long, String> planTitles = planTitleMap(new ArrayList<>(planCount.keySet()));
        List<PlanDistributionVO> planDistribution = planCount.entrySet().stream()
                .map(e -> new PlanDistributionVO(e.getKey(), planTitles.get(e.getKey()), e.getValue()))
                .sorted(Comparator.comparingLong(PlanDistributionVO::getCount).reversed())
                .toList();
        vo.setPlanDistribution(planDistribution);

        if (records.isEmpty()) {
            return vo;
        }
        Set<Long> studentIds = new HashSet<>();
        long totalDuration = 0;
        long todayRecords = 0;
        for (ClockRecord record : records) {
            studentIds.add(record.getStudentId());
            if (record.getDuration() != null) {
                totalDuration += record.getDuration();
            }
            if (today.equals(record.getClockDate())) {
                todayRecords++;
            }
        }
        vo.setStudentCount(studentIds.size());
        vo.setTotalDuration(totalDuration);
        vo.setAvgDuration(records.isEmpty() ? 0
                : Math.round(totalDuration * 10.0 / records.size()) / 10.0);
        vo.setTodayRecords(todayRecords);

        // 班级维度：按学生当前班级汇总打卡次数与参与人数
        Map<Long, Student> studentMap = studentMapper.selectBatchIds(studentIds).stream()
                .collect(Collectors.toMap(Student::getId, Function.identity()));
        Map<String, ClassClockStatVO> classMap = new LinkedHashMap<>();
        Map<String, Set<Long>> classStudents = new HashMap<>();
        for (ClockRecord record : records) {
            Student student = studentMap.get(record.getStudentId());
            String className = student == null || student.getClassName() == null
                    ? "未分班" : student.getClassName();
            ClassClockStatVO stat = classMap.computeIfAbsent(className, k -> {
                ClassClockStatVO c = new ClassClockStatVO();
                c.setClassName(k);
                return c;
            });
            stat.setClockCount(stat.getClockCount() + 1);
            if (record.getDuration() != null) {
                stat.setTotalDuration(stat.getTotalDuration() + record.getDuration());
            }
            classStudents.computeIfAbsent(className, k -> new HashSet<>()).add(record.getStudentId());
        }
        classStudents.forEach((className, ids) ->
                classMap.get(className).setStudentCount(ids.size()));
        List<ClassClockStatVO> classStats = new ArrayList<>(classMap.values());
        classStats.sort(Comparator.comparingLong(ClassClockStatVO::getClockCount).reversed());
        vo.setClassStats(classStats);
        return vo;
    }

    /** 连续打卡天数：今天有打卡从今天算，否则从昨天向前算 */
    private int continuousDays(Set<LocalDate> days, LocalDate today) {
        LocalDate cursor = days.contains(today) ? today : today.minusDays(1);
        int count = 0;
        while (days.contains(cursor)) {
            count++;
            cursor = cursor.minusDays(1);
        }
        return count;
    }

    private Map<Long, String> planTitleMap(List<Long> planIds) {
        if (planIds.isEmpty()) {
            return Map.of();
        }
        return actionPlanMapper.selectBatchIds(planIds).stream()
                .collect(Collectors.toMap(ActionPlan::getId, ActionPlan::getTitle));
    }
}
