package com.fitness.service;

/**
 * 评分项目元数据：权重与方向（bmi / higher_better / lower_better）
 */
public class StandardItemMeta {

    private final double weight;
    private final String type;

    public StandardItemMeta(double weight, String type) {
        this.weight = weight;
        this.type = type;
    }

    public double getWeight() {
        return weight;
    }

    public String getType() {
        return type;
    }
}
