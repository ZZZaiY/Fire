package com.fitness.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * 学生新增/修改请求（接口 #17、#18）
 */
@Schema(description = "学生信息")
public class StudentDTO {

    @Schema(description = "学号")
    @NotBlank(message = "学号不能为空")
    @Pattern(regexp = "^[A-Za-z0-9]{4,20}$", message = "学号只能为 4~20 位字母或数字")
    private String studentNo;

    @NotBlank(message = "姓名不能为空")
    @Size(min = 2, max = 20, message = "姓名长度应为 2~20 个字符")
    private String name;

    @Schema(description = "1 男 2 女")
    @NotNull(message = "性别不能为空")
    @Min(value = 1, message = "性别只能为 1（男）或 2（女）")
    @Max(value = 2, message = "性别只能为 1（男）或 2（女）")
    private Integer gender;

    @Schema(description = "大一~大四")
    @NotBlank(message = "年级不能为空")
    @Pattern(regexp = "^(大一|大二|大三|大四)$", message = "年级只能为 大一/大二/大三/大四")
    private String grade;

    @NotBlank(message = "班级不能为空")
    @Size(max = 50, message = "班级名称不能超过 50 字")
    private String className;

    @NotBlank(message = "学院不能为空")
    @Size(max = 50, message = "学院名称不能超过 50 字")
    private String college;

    @Schema(description = "1 正常 0 停用，默认 1")
    @Min(value = 0, message = "状态只能为 0 或 1")
    @Max(value = 1, message = "状态只能为 0 或 1")
    private Integer status;

    public String getStudentNo() {
        return studentNo;
    }

    public void setStudentNo(String studentNo) {
        this.studentNo = studentNo;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getGender() {
        return gender;
    }

    public void setGender(Integer gender) {
        this.gender = gender;
    }

    public String getGrade() {
        return grade;
    }

    public void setGrade(String grade) {
        this.grade = grade;
    }

    public String getClassName() {
        return className;
    }

    public void setClassName(String className) {
        this.className = className;
    }

    public String getCollege() {
        return college;
    }

    public void setCollege(String college) {
        this.college = college;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }
}
