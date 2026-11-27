package com.fitness.vo;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.ArrayList;
import java.util.List;

/**
 * 教师端打卡统计（接口 #33）
 */
@Schema(description = "教师端打卡统计")
public class AdminClockStatVO {

    private long totalRecords;
    @Schema(description = "有打卡记录的学生数")
    private long studentCount;
    private long totalDuration;
    @Schema(description = "平均每次运动时长（分钟，保留 1 位）")
    private double avgDuration;
    @Schema(description = "今日打卡次数")
    private long todayRecords;
    @Schema(description = "按班级汇总，打卡次数降序")
    private List<ClassClockStatVO> classStats = new ArrayList<>();
    @Schema(description = "最近 7 天每日打卡趋势（含今天，升序）")
    private List<DailyTrendVO> dailyTrend = new ArrayList<>();
    @Schema(description = "按运动方案汇总，打卡次数降序")
    private List<PlanDistributionVO> planDistribution = new ArrayList<>();

    public List<DailyTrendVO> getDailyTrend() {
        return dailyTrend;
    }

    public void setDailyTrend(List<DailyTrendVO> dailyTrend) {
        this.dailyTrend = dailyTrend;
    }

    public List<PlanDistributionVO> getPlanDistribution() {
        return planDistribution;
    }

    public void setPlanDistribution(List<PlanDistributionVO> planDistribution) {
        this.planDistribution = planDistribution;
    }

    public long getTotalRecords() {
        return totalRecords;
    }

    public void setTotalRecords(long totalRecords) {
        this.totalRecords = totalRecords;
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

    public double getAvgDuration() {
        return avgDuration;
    }

    public void setAvgDuration(double avgDuration) {
        this.avgDuration = avgDuration;
    }

    public long getTodayRecords() {
        return todayRecords;
    }

    public void setTodayRecords(long todayRecords) {
        this.todayRecords = todayRecords;
    }

    public List<ClassClockStatVO> getClassStats() {
        return classStats;
    }

    public void setClassStats(List<ClassClockStatVO> classStats) {
        this.classStats = classStats;
    }
}
