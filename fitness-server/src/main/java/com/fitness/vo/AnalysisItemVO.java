package com.fitness.vo;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 单项体质分析结果
 */
@Schema(description = "单项体质分析")
public class AnalysisItemVO {

    /** 配置化评分项 key：bmi / vitalCapacity / run50m / standingJump / sitReach / strength / enduranceRun */
    private String key;
    private String name;
    private Integer score;
    /** 优秀 / 良好 / 及格 / 不及格 / 缺测 */
    private String level;
    /** 薄弱项：得分 < 60 */
    private boolean weak;
    /** 待提升：60 ≤ 得分 < 70 */
    private boolean improve;

    public AnalysisItemVO() {
    }

    public AnalysisItemVO(String key, String name, Integer score) {
        this.key = key;
        this.name = name;
        this.score = score;
        this.level = levelOf(score);
        this.weak = score != null && score < 60;
        this.improve = score != null && score >= 60 && score < 70;
    }

    /** 与总分等级口径一致的四档划分 */
    private static String levelOf(Integer score) {
        if (score == null) {
            return "缺测";
        }
        if (score >= 90) {
            return "优秀";
        }
        if (score >= 80) {
            return "良好";
        }
        if (score >= 60) {
            return "及格";
        }
        return "不及格";
    }

    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getScore() {
        return score;
    }

    public void setScore(Integer score) {
        this.score = score;
    }

    public String getLevel() {
        return level;
    }

    public void setLevel(String level) {
        this.level = level;
    }

    public boolean isWeak() {
        return weak;
    }

    public void setWeak(boolean weak) {
        this.weak = weak;
    }

    public boolean isImprove() {
        return improve;
    }

    public void setImprove(boolean improve) {
        this.improve = improve;
    }
}
