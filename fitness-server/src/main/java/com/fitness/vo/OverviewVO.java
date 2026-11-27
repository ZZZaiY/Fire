package com.fitness.vo;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.util.List;

/**
 * 全校概览统计（接口 #29）。
 * 百分比字段统一为 0~1 小数（保留 2 位），与执行书补充修正的 #29 契约一致。
 */
@Schema(description = "全校概览统计")
public class OverviewVO {

    private String schoolYear;

    @Schema(description = "学生总数（t_student 全量）")
    private long studentTotal;

    @Schema(description = "已体测学生数（该学年有成绩的不同学生数）")
    private long testedCount;

    @Schema(description = "未体测学生数 = studentTotal - testedCount")
    private long untestedCount;

    @Schema(description = "成绩记录数（该学年全部记录）")
    private long recordCount;

    private long classCount;
    private long collegeCount;
    private BigDecimal avgScore;
    private BigDecimal maxScore;
    private BigDecimal minScore;

    private long excellentCount;
    private long goodCount;
    private long passCount;
    private long failCount;

    /** 以下为百分比，0~1 小数，保留 2 位；分母为 testedCount */
    private double excellentRate;
    private double goodRate;
    private double passRate;
    private double failRate;

    @Schema(description = "成绩等级分布（四档人数，按学生去重，四档之和 = testedCount）")
    private LevelDistributionVO levelDistribution;

    @Schema(description = "年级分布（按成绩快照 grade 分组；rate 为 0~1 小数）")
    private List<GradeDistributionVO> gradeDistribution;

    @Schema(description = "打卡总记录数（全量，实时查询，不受统计缓存影响）")
    private long clockTotal;

    public String getSchoolYear() {
        return schoolYear;
    }

    public void setSchoolYear(String schoolYear) {
        this.schoolYear = schoolYear;
    }

    public long getStudentTotal() {
        return studentTotal;
    }

    public void setStudentTotal(long studentTotal) {
        this.studentTotal = studentTotal;
    }

    public long getTestedCount() {
        return testedCount;
    }

    public void setTestedCount(long testedCount) {
        this.testedCount = testedCount;
    }

    public long getUntestedCount() {
        return untestedCount;
    }

    public void setUntestedCount(long untestedCount) {
        this.untestedCount = untestedCount;
    }

    public long getRecordCount() {
        return recordCount;
    }

    public void setRecordCount(long recordCount) {
        this.recordCount = recordCount;
    }

    public long getClassCount() {
        return classCount;
    }

    public void setClassCount(long classCount) {
        this.classCount = classCount;
    }

    public long getCollegeCount() {
        return collegeCount;
    }

    public void setCollegeCount(long collegeCount) {
        this.collegeCount = collegeCount;
    }

    public BigDecimal getAvgScore() {
        return avgScore;
    }

    public void setAvgScore(BigDecimal avgScore) {
        this.avgScore = avgScore;
    }

    public BigDecimal getMaxScore() {
        return maxScore;
    }

    public void setMaxScore(BigDecimal maxScore) {
        this.maxScore = maxScore;
    }

    public BigDecimal getMinScore() {
        return minScore;
    }

    public void setMinScore(BigDecimal minScore) {
        this.minScore = minScore;
    }

    public long getExcellentCount() {
        return excellentCount;
    }

    public void setExcellentCount(long excellentCount) {
        this.excellentCount = excellentCount;
    }

    public long getGoodCount() {
        return goodCount;
    }

    public void setGoodCount(long goodCount) {
        this.goodCount = goodCount;
    }

    public long getPassCount() {
        return passCount;
    }

    public void setPassCount(long passCount) {
        this.passCount = passCount;
    }

    public long getFailCount() {
        return failCount;
    }

    public void setFailCount(long failCount) {
        this.failCount = failCount;
    }

    public double getExcellentRate() {
        return excellentRate;
    }

    public void setExcellentRate(double excellentRate) {
        this.excellentRate = excellentRate;
    }

    public double getGoodRate() {
        return goodRate;
    }

    public void setGoodRate(double goodRate) {
        this.goodRate = goodRate;
    }

    public double getPassRate() {
        return passRate;
    }

    public void setPassRate(double passRate) {
        this.passRate = passRate;
    }

    public double getFailRate() {
        return failRate;
    }

    public void setFailRate(double failRate) {
        this.failRate = failRate;
    }

    public LevelDistributionVO getLevelDistribution() {
        return levelDistribution;
    }

    public void setLevelDistribution(LevelDistributionVO levelDistribution) {
        this.levelDistribution = levelDistribution;
    }

    public List<GradeDistributionVO> getGradeDistribution() {
        return gradeDistribution;
    }

    public void setGradeDistribution(List<GradeDistributionVO> gradeDistribution) {
        this.gradeDistribution = gradeDistribution;
    }

    public long getClockTotal() {
        return clockTotal;
    }

    public void setClockTotal(long clockTotal) {
        this.clockTotal = clockTotal;
    }
}
