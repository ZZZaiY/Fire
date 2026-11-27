package com.fitness.controller;

import com.fitness.annotation.RequireRole;
import com.fitness.common.PageResult;
import com.fitness.common.R;
import com.fitness.dto.ClockDTO;
import com.fitness.service.AnalysisService;
import com.fitness.service.ClockService;
import com.fitness.service.PlanMatchService;
import com.fitness.service.StudentRecordService;
import com.fitness.util.UserContext;
import com.fitness.vo.AnalysisVO;
import com.fitness.vo.ClockRecordVO;
import com.fitness.vo.ClockStatVO;
import com.fitness.vo.FitnessRecordVO;
import com.fitness.vo.PlanDetailVO;
import com.fitness.vo.PlanVO;
import com.fitness.vo.TrendVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

/**
 * 学生端接口（#7–#15）
 */
@Tag(name = "学生端")
@Validated
@RequireRole("STUDENT")
@RestController
@RequestMapping("/api/student")
public class StudentController {

    private final StudentRecordService studentRecordService;
    private final AnalysisService analysisService;
    private final PlanMatchService planMatchService;
    private final ClockService clockService;

    public StudentController(StudentRecordService studentRecordService, AnalysisService analysisService,
                             PlanMatchService planMatchService, ClockService clockService) {
        this.studentRecordService = studentRecordService;
        this.analysisService = analysisService;
        this.planMatchService = planMatchService;
        this.clockService = clockService;
    }

    @Operation(summary = "#7 我的成绩列表（分页）")
    @GetMapping("/records")
    public R<PageResult<FitnessRecordVO>> records(
            @RequestParam(required = false) String schoolYear,
            @RequestParam(required = false) Integer semester,
            @RequestParam(defaultValue = "1") @Min(1) long pageNum,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) long pageSize) {
        return R.ok(studentRecordService.pageRecords(UserContext.getUserId(), schoolYear, semester, pageNum, pageSize));
    }

    @Operation(summary = "#8 成绩详情")
    @GetMapping("/records/{id}")
    public R<FitnessRecordVO> recordDetail(@PathVariable Long id) {
        return R.ok(studentRecordService.detail(UserContext.getUserId(), id));
    }

    @Operation(summary = "#9 成绩趋势（按学年学期升序）")
    @GetMapping("/records/trend")
    public R<List<TrendVO>> trend() {
        return R.ok(studentRecordService.trend(UserContext.getUserId()));
    }

    @Operation(summary = "#10 体质分析（薄弱项 + 文字建议，缓存 60 分钟）")
    @GetMapping("/analysis/{recordId}")
    public R<AnalysisVO> analysis(@PathVariable Long recordId) {
        return R.ok(analysisService.analyze(UserContext.getUserId(), recordId));
    }

    @Operation(summary = "#11 匹配运动方案（薄弱项 top3，无匹配降级综合）")
    @GetMapping("/plans")
    public R<List<PlanVO>> plans(@RequestParam(required = false) Long recordId) {
        return R.ok(planMatchService.listForStudent(UserContext.getUserId(), recordId));
    }

    @Operation(summary = "#12 运动方案详情（含周计划）")
    @GetMapping("/plans/{id}")
    public R<PlanDetailVO> planDetail(@PathVariable Long id) {
        return R.ok(planMatchService.detail(id));
    }

    @Operation(summary = "#13 运动打卡（Redis SETNX + 唯一索引幂等）")
    @PostMapping("/clock")
    public R<ClockRecordVO> clock(@Valid @RequestBody ClockDTO dto) {
        return R.ok("打卡成功", clockService.clock(UserContext.getUserId(), dto));
    }

    @Operation(summary = "#14 打卡记录（分页，可按日期区间）")
    @GetMapping("/clock/records")
    public R<PageResult<ClockRecordVO>> clockRecords(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(defaultValue = "1") @Min(1) long pageNum,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) long pageSize) {
        return R.ok(clockService.pageRecords(UserContext.getUserId(), startDate, endDate, pageNum, pageSize));
    }

    @Operation(summary = "#15 打卡统计（累计/本周/本月/连续天数）")
    @GetMapping("/clock/stat")
    public R<ClockStatVO> clockStat() {
        return R.ok(clockService.stat(UserContext.getUserId()));
    }
}
