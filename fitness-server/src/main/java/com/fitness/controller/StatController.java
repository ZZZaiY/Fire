package com.fitness.controller;

import com.fitness.annotation.RequireRole;
import com.fitness.common.R;
import com.fitness.service.StatService;
import com.fitness.vo.ClassStatVO;
import com.fitness.vo.GradeStatVO;
import com.fitness.vo.OverviewVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 教师端统计接口（#29–#31）
 */
@Tag(name = "教师端-统计")
@RequireRole("TEACHER")
@RestController
@RequestMapping("/api/admin/stat")
public class StatController {

    private final StatService statService;

    public StatController(StatService statService) {
        this.statService = statService;
    }

    @Operation(summary = "#29 全校概览（人数/均分/等级分布）")
    @GetMapping("/overview")
    public R<OverviewVO> overview(@RequestParam(required = false) String schoolYear) {
        return R.ok(statService.overview(schoolYear));
    }

    @Operation(summary = "#30 班级统计（按快照 class_name/college 分组）")
    @GetMapping("/class")
    public R<List<ClassStatVO>> classStats(@RequestParam(required = false) String schoolYear) {
        return R.ok(statService.classStats(schoolYear));
    }

    @Operation(summary = "#31 年级统计（按快照 grade 分组）")
    @GetMapping("/grade")
    public R<List<GradeStatVO>> gradeStats(@RequestParam(required = false) String schoolYear) {
        return R.ok(statService.gradeStats(schoolYear));
    }
}
