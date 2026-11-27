package com.fitness.entity;

/**
 * 周计划中的单个训练动作
 */
public class PlanItem {

    private String name;
    /** 时长（分钟） */
    private Integer duration;
    /** 组数，如 "3组" */
    private String sets;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getDuration() {
        return duration;
    }

    public void setDuration(Integer duration) {
        this.duration = duration;
    }

    public String getSets() {
        return sets;
    }

    public void setSets(String sets) {
        this.sets = sets;
    }
}
