package com.fitness.service;

/**
 * 单个评分区间：值落在 [min, max] 时得 score 分
 */
public class ScoreRange {

    private final double min;
    private final double max;
    private final int score;

    public ScoreRange(double min, double max, int score) {
        this.min = min;
        this.max = max;
        this.score = score;
    }

    public double getMin() {
        return min;
    }

    public double getMax() {
        return max;
    }

    public int getScore() {
        return score;
    }
}
