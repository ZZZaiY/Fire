package com.fitness.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 评分计算结果
 */
public class ScoreResult {

    private BigDecimal bmi;
    private Integer bmiScore;
    private Integer vitalScore;
    private Integer run50Score;
    private Integer jumpScore;
    private Integer sitReachScore;
    private Integer strengthScore;
    private Integer enduranceScore;
    private Integer enduranceSeconds;
    private BigDecimal totalScore;
    private String gradeLevel;
    /** item key → 得分 */
    private final Map<String, Integer> itemScores = new LinkedHashMap<>();
    /** 空值项（跳过计分，仅提示） */
    private final List<String> missingItems = new ArrayList<>();

    public BigDecimal getBmi() {
        return bmi;
    }

    public void setBmi(BigDecimal bmi) {
        this.bmi = bmi;
    }

    public Integer getBmiScore() {
        return bmiScore;
    }

    public void setBmiScore(Integer bmiScore) {
        this.bmiScore = bmiScore;
    }

    public Integer getVitalScore() {
        return vitalScore;
    }

    public void setVitalScore(Integer vitalScore) {
        this.vitalScore = vitalScore;
    }

    public Integer getRun50Score() {
        return run50Score;
    }

    public void setRun50Score(Integer run50Score) {
        this.run50Score = run50Score;
    }

    public Integer getJumpScore() {
        return jumpScore;
    }

    public void setJumpScore(Integer jumpScore) {
        this.jumpScore = jumpScore;
    }

    public Integer getSitReachScore() {
        return sitReachScore;
    }

    public void setSitReachScore(Integer sitReachScore) {
        this.sitReachScore = sitReachScore;
    }

    public Integer getStrengthScore() {
        return strengthScore;
    }

    public void setStrengthScore(Integer strengthScore) {
        this.strengthScore = strengthScore;
    }

    public Integer getEnduranceScore() {
        return enduranceScore;
    }

    public void setEnduranceScore(Integer enduranceScore) {
        this.enduranceScore = enduranceScore;
    }

    public Integer getEnduranceSeconds() {
        return enduranceSeconds;
    }

    public void setEnduranceSeconds(Integer enduranceSeconds) {
        this.enduranceSeconds = enduranceSeconds;
    }

    public BigDecimal getTotalScore() {
        return totalScore;
    }

    public void setTotalScore(BigDecimal totalScore) {
        this.totalScore = totalScore;
    }

    public String getGradeLevel() {
        return gradeLevel;
    }

    public void setGradeLevel(String gradeLevel) {
        this.gradeLevel = gradeLevel;
    }

    public Map<String, Integer> getItemScores() {
        return itemScores;
    }

    public List<String> getMissingItems() {
        return missingItems;
    }
}
