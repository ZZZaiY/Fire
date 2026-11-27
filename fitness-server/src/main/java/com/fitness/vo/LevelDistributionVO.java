package com.fitness.vo;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 成绩等级分布（接口 #29）。
 * 口径：只统计已体测学生，按 t_fitness_record.grade_level 直接计数，不重算；
 * 同一学生同一学年取最新一条成绩（MAX(id)）去重，保证四档之和 = testedCount。
 */
@Schema(description = "成绩等级分布（四档人数，按学生去重）")
public class LevelDistributionVO {

    private long excellent;
    private long good;
    private long pass;
    private long fail;

    public long getExcellent() {
        return excellent;
    }

    public void setExcellent(long excellent) {
        this.excellent = excellent;
    }

    public long getGood() {
        return good;
    }

    public void setGood(long good) {
        this.good = good;
    }

    public long getPass() {
        return pass;
    }

    public void setPass(long pass) {
        this.pass = pass;
    }

    public long getFail() {
        return fail;
    }

    public void setFail(long fail) {
        this.fail = fail;
    }

    /** 四档之和，用于自检与口径核验 */
    public long sum() {
        return excellent + good + pass + fail;
    }
}
