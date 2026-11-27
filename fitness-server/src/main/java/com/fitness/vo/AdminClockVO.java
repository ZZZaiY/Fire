package com.fitness.vo;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 教师端打卡记录（接口 #32）
 */
@Schema(description = "教师端打卡记录")
public class AdminClockVO extends ClockRecordVO {

    private Long studentId;
    private String studentNo;
    private String name;
    @Schema(description = "班级快照来源：学生当前班级")
    private String className;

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

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getClassName() {
        return className;
    }

    public void setClassName(String className) {
        this.className = className;
    }
}
