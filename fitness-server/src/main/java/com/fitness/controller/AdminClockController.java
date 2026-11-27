package com.fitness.controller;

import com.fitness.annotation.RequireRole;
import com.fitness.common.PageResult;
import com.fitness.common.R;
import com.fitness.service.ClockService;
import com.fitness.vo.AdminClockStatVO;
import com.fitness.vo.AdminClockVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

/**
 * 教师端打卡接口（#32–#33）
 */
@Tag(name = "教师端-打卡")
@Validated
@RequireRole("TEACHER")
@RestController
@RequestMapping("/api/admin/clock")
public class AdminClockController {

    private final ClockService clockService;

    public AdminClockController(ClockService clockService) {
        this.clockService = clockService;
    }

    @Operation(summary = "#32 打卡记录（分页，可按关键字/学号/班级/日期筛选）")
    @GetMapping
    public R<PageResult<AdminClockVO>> list(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String studentNo,
            @RequestParam(required = false) String className,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(defaultValue = "1") @Min(1) long pageNum,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) long pageSize) {
        return R.ok(clockService.adminPage(keyword, studentNo, className, startDate, endDate, pageNum, pageSize));
    }

    @Operation(summary = "#33 打卡统计（总量 + 班级维度）")
    @GetMapping("/stat")
    public R<AdminClockStatVO> stat() {
        return R.ok(clockService.adminStat());
    }
}
