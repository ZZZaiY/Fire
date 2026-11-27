package com.fitness.controller;

import com.fitness.annotation.RequireRole;
import com.fitness.common.PageResult;
import com.fitness.common.R;
import com.fitness.dto.StudentDTO;
import com.fitness.dto.StudentQueryDTO;
import com.fitness.service.StudentAdminService;
import com.fitness.vo.ImportResultVO;
import com.fitness.vo.StudentVO;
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
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/**
 * 教师端学生管理接口（#16–#21）
 */
@Tag(name = "教师端-学生")
@Validated
@RequireRole("TEACHER")
@RestController
@RequestMapping("/api/admin/students")
public class AdminStudentController {

    private final StudentAdminService studentAdminService;

    public AdminStudentController(StudentAdminService studentAdminService) {
        this.studentAdminService = studentAdminService;
    }

    @Operation(summary = "#16 学生列表（分页+关键字/班级/年级筛选）")
    @GetMapping
    public R<PageResult<StudentVO>> list(@Valid StudentQueryDTO query) {
        return R.ok(studentAdminService.page(query));
    }

    @Operation(summary = "#17 新增学生")
    @PostMapping
    public R<StudentVO> create(@Valid @RequestBody StudentDTO dto) {
        return R.ok("新增成功", studentAdminService.create(dto));
    }

    @Operation(summary = "#18 修改学生（不回溯更新历史成绩快照）")
    @PutMapping("/{id}")
    public R<StudentVO> update(@PathVariable Long id, @Valid @RequestBody StudentDTO dto) {
        return R.ok("修改成功", studentAdminService.update(id, dto));
    }

    @Operation(summary = "#19 删除学生（存在成绩/打卡数据时拒绝）")
    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        studentAdminService.delete(id);
        return R.ok();
    }

    @Operation(summary = "#20 下载学生导入模板")
    @GetMapping("/template")
    public void template(HttpServletResponse response) {
        studentAdminService.downloadTemplate(response);
    }

    @Operation(summary = "#21 Excel 导入学生（错误行收集后继续解析）")
    @PostMapping("/import")
    public R<ImportResultVO> importStudents(@RequestPart("file") MultipartFile file) {
        return R.ok(studentAdminService.importStudents(file));
    }
}
