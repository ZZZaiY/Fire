package com.fitness.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/**
 * 学生打卡请求（接口 #13）
 */
@Schema(description = "打卡请求")
public class ClockDTO {

    @NotNull(message = "运动方案不能为空")
    private Long planId;

    @Schema(description = "打卡日期，默认今天，不能晚于今天")
    private LocalDate clockDate;

    @Schema(description = "运动时长（分钟）")
    @Min(value = 1, message = "运动时长至少 1 分钟")
    @Max(value = 300, message = "运动时长不能超过 300 分钟")
    private Integer duration;

    @Schema(description = "感受：1 轻松 2 适中 3 吃力")
    @Min(value = 1, message = "感受只能为 1~3")
    @Max(value = 3, message = "感受只能为 1~3")
    private Integer feeling;

    @Size(max = 255, message = "打卡内容不能超过 255 字")
    private String content;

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
}
