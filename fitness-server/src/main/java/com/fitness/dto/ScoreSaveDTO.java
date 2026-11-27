package com.fitness.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.time.LocalDate;

@Schema(description = "教师录入/修改体测成绩")
public class ScoreSaveDTO extends ScoreRawDTO {

    @Schema(description = "学生ID（与学号二选一，二者都传时必须指向同一学生）")
    private Long studentId;

    @Schema(description = "学号（与 studentId 二选一，二者都传时必须指向同一学生）")
    private String studentNo;

    @Schema(description = "学年，如 2025-2026", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "学年不能为空")
    @Pattern(regexp = "^\\d{4}-\\d{4}$", message = "学年格式应为 yyyy-yyyy")
    private String schoolYear;

    @Schema(description = "学期：1 / 2", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "学期不能为空")
    @Min(value = 1, message = "学期只能为 1 或 2")
    @Max(value = 2, message = "学期只能为 1 或 2")
    private Integer semester;

    @Schema(description = "测试日期，默认今天")
    private LocalDate testDate;

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    public String getStudentNo() {
        return studentNo;
    }

    public void setStudentNo(String studentNo) {
        this.studentNo = studentNo;
    }

    public String getSchoolYear() {
        return schoolYear;
    }

    public void setSchoolYear(String schoolYear) {
        this.schoolYear = schoolYear;
    }

    public Integer getSemester() {
        return semester;
    }

    public void setSemester(Integer semester) {
        this.semester = semester;
    }

    public LocalDate getTestDate() {
        return testDate;
    }

    public void setTestDate(LocalDate testDate) {
        this.testDate = testDate;
    }
}
