package com.fitness.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 打卡记录实体（t_clock_record）。
 * 幂等由 Redis SETNX + 唯一索引 uk_student_plan_date 双重保证。
 */
@TableName("t_clock_record")
public class ClockRecord {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long studentId;
    private Long planId;
    private LocalDate clockDate;
    /** 运动时长（分钟） */
    private Integer duration;
    /** 感受：1 轻松 2 适中 3 吃力 */
    private Integer feeling;
    private String content;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    public Long getPlanId() {
        return planId;
    }

    public void setPlanId(Long planId) {
        this.planId = planId;
    }

    public LocalDate getClockDate() {
        return clockDate;
    }

    public void setClockDate(LocalDate clockDate) {
        this.clockDate = clockDate;
    }

    public Integer getDuration() {
        return duration;
    }

    public void setDuration(Integer duration) {
        this.duration = duration;
    }

    public Integer getFeeling() {
        return feeling;
    }

    public void setFeeling(Integer feeling) {
        this.feeling = feeling;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }
}
