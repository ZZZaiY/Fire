package com.fitness.vo;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;

/**
 * 学生打卡统计（接口 #15）
 */
@Schema(description = "学生打卡统计")
public class ClockStatVO {

    @Schema(description = "累计打卡天数（按日期去重）")
    private long totalDays;
    @Schema(description = "累计打卡次数")
    private long totalCount;
    @Schema(description = "累计运动时长（分钟）")
    private long totalDuration;
    @Schema(description = "本周打卡次数")
    private long weekCount;
    @Schema(description = "本月打卡次数")
    private long monthCount;
    @Schema(description = "连续打卡天数（今天未打卡则从昨天向前计算）")
    private int continuousDays;
    @Schema(description = "最近一次打卡日期")
    private LocalDate lastClockDate;

    public long getTotalDays() {
        return totalDays;
    }

    public void setTotalDays(long totalDays) {
        this.totalDays = totalDays;
    }

    public long getTotalCount() {
        return totalCount;
    }

    public void setTotalCount(long totalCount) {
        this.totalCount = totalCount;
    }

    public long getTotalDuration() {
        return totalDuration;
    }

    public void setTotalDuration(long totalDuration) {
        this.totalDuration = totalDuration;
    }

    public long getWeekCount() {
        return weekCount;
    }

    public void setWeekCount(long weekCount) {
        this.weekCount = weekCount;
    }

    public long getMonthCount() {
        return monthCount;
    }

    public void setMonthCount(long monthCount) {
        this.monthCount = monthCount;
    }

    public int getContinuousDays() {
        return continuousDays;
    }

    public void setContinuousDays(int continuousDays) {
        this.continuousDays = continuousDays;
    }

    public LocalDate getLastClockDate() {
        return lastClockDate;
    }

    public void setLastClockDate(LocalDate lastClockDate) {
        this.lastClockDate = lastClockDate;
    }
}
