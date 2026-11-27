package com.fitness.entity;

import java.util.ArrayList;
import java.util.List;

/**
 * 周计划中的单日安排
 */
public class WeekDayPlan {

    /** 1~7，周一~周日 */
    private Integer day;
    private String title;
    private List<PlanItem> items = new ArrayList<>();

    public Integer getDay() {
        return day;
    }

    public void setDay(Integer day) {
        this.day = day;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public List<PlanItem> getItems() {
        return items;
    }

    public void setItems(List<PlanItem> items) {
        this.items = items;
    }
}
