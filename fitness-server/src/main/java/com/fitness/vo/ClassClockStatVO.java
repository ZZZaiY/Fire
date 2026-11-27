package com.fitness.vo;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 班级打卡统计（接口 #33）
 */
@Schema(description = "班级打卡统计")
public class ClassClockStatVO {

    private String className;
    private long clockCount;
    @Schema(description = "参与打卡的学生数")
    private long studentCount;
    private long totalDuration;

    public String getClassName() {
        return className;
    }

    public void setClassName(String className) {
        this.className = className;
    }

    public long getClockCount() {
        return clockCount;
    }

    public void setClockCount(long clockCount) {
        this.clockCount = clockCount;
    }

    public long getStudentCount() {
        return studentCount;
    }

    public void setStudentCount(long studentCount) {
        this.studentCount = studentCount;
    }

    public long getTotalDuration() {
        return totalDuration;
    }

    public void setTotalDuration(long totalDuration) {
        this.totalDuration = totalDuration;
    }
}
