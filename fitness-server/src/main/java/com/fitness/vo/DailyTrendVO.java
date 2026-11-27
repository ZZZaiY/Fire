package com.fitness.vo;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;

/**
 * 每日打卡趋势项（#33 dailyTrend）。
 * 固定返回最近 7 天（含今天），无打卡的日期 count=0。
 */
@Schema(description = "每日打卡趋势项")
public class DailyTrendVO {

    @Schema(description = "日期 yyyy-MM-dd")
    private LocalDate date;

    @Schema(description = "当日打卡次数")
    private long count;

    public DailyTrendVO() {
    }

    public DailyTrendVO(LocalDate date, long count) {
        this.date = date;
        this.count = count;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public long getCount() {
        return count;
    }

    public void setCount(long count) {
        this.count = count;
    }
}
