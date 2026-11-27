package com.fitness.entity;

import java.util.ArrayList;
import java.util.List;

/**
 * 周计划（t_action_plan.weekly_plan 的 JSON 结构，执行书 6.5）
 */
public class WeeklyPlan {

    private List<WeekDayPlan> weekDays = new ArrayList<>();

    public List<WeekDayPlan> getWeekDays() {
        return weekDays;
    }

    public void setWeekDays(List<WeekDayPlan> weekDays) {
        this.weekDays = weekDays;
    }
}
