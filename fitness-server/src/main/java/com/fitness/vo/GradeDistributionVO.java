package com.fitness.vo;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 年级分布项（#29 gradeDistribution）。
 * 设计稿未给出该数组的元素结构，按“年级 + 记录数 + 占比”定义；
 * 占比随 #29 契约统一为 0~1 小数（保留 2 位）。
 */
@Schema(description = "年级分布项")
public class GradeDistributionVO {

    @Schema(description = "年级快照：大一/大二/大三/大四")
    private String grade;

    @Schema(description = "该年级成绩记录数")
    private long count;

    @Schema(description = "占该学年已体测学生数的比例，0~1 小数，保留 2 位")
    private double rate;

    public String getGrade() {
        return grade;
    }

    public void setGrade(String grade) {
        this.grade = grade;
    }

    public long getCount() {
        return count;
    }

    public void setCount(long count) {
        this.count = count;
    }

    public double getRate() {
        return rate;
    }

    public void setRate(double rate) {
        this.rate = rate;
    }
}
