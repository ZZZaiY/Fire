package com.fitness.vo;

import com.fitness.entity.WeeklyPlan;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 运动方案详情（接口 #12），在摘要基础上补充周计划
 */
@Schema(description = "运动方案详情")
public class PlanDetailVO extends PlanVO {

    private WeeklyPlan weeklyPlan;

    public WeeklyPlan getWeeklyPlan() {
        return weeklyPlan;
    }

    public void setWeeklyPlan(WeeklyPlan weeklyPlan) {
        this.weeklyPlan = weeklyPlan;
    }
}
