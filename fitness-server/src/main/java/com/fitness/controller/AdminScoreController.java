package com.fitness.controller;

import com.fitness.annotation.RequireRole;
import com.fitness.common.PageResult;
import com.fitness.common.R;
import com.fitness.dto.ScoreQueryDTO;
import com.fitness.dto.ScoreSaveDTO;
import com.fitness.service.ScoreManageService;
import com.fitness.vo.FitnessRecordVO;
import com.fitness.vo.ImportResultVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/**
 * 教师端成绩管理接口（#22–#28）
 */
@Tag(name = "教师端-成绩")
@Validated
@RequireRole("TEACHER")
@RestController
@RequestMapping("/api/admin/scores")
public class AdminScoreController {

    private final ScoreManageService scoreManageService;

    public AdminScoreController(ScoreManageService scoreManageService) {
        this.scoreManageService = scoreManageService;
    }

    @Operation(summary = "#22 成绩列表（分页+多条件）")
    @GetMapping
    public R<PageResult<FitnessRecordVO>> list(@Valid ScoreQueryDTO query) {
        return R.ok(scoreManageService.pageScores(query));
    }

    @Operation(summary = "#23 录入成绩（服务端重算分数）")
    @PostMapping
    public R<FitnessRecordVO> save(@Valid @RequestBody ScoreSaveDTO dto) {
        return R.ok("录入成功", scoreManageService.save(dto));
    }

    @Operation(summary = "#24 修改成绩（重算分数，快照字段不变）")
    @PutMapping("/{id}")
    public R<FitnessRecordVO> update(@PathVariable Long id, @Valid @RequestBody ScoreSaveDTO dto) {
        return R.ok("修改成功", scoreManageService.update(id, dto));
    }

    @Operation(summary = "#25 删除成绩")
    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        scoreManageService.delete(id);
        return R.ok();
    }

    @Operation(summary = "#26 下载成绩导入模板")
    @GetMapping("/template")
    public void template(HttpServletResponse response) {
        scoreManageService.downloadTemplate(response);
    }

    @Operation(summary = "#27 Excel 导入成绩（错误行收集后继续）")
    @PostMapping("/import")
    public R<ImportResultVO> importScores(@RequestPart("file") MultipartFile file) {
        return R.ok(scoreManageService.importScores(file));
    }

    @Operation(summary = "#28 导出成绩 Excel")
    @GetMapping("/export")
    public void export(@Valid ScoreQueryDTO query, HttpServletResponse response) {
        scoreManageService.exportScores(query, response);
    }
}
