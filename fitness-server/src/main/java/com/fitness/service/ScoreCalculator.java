package com.fitness.service;

import com.fitness.dto.ScoreRawDTO;
import com.fitness.util.TimeFormatUtil;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;

/**
 * 体测评分计算器：
 * BMI = 体重 / 身高(m)^2（存 2 位，查表用 1 位）；
 * 单项得分查配置表；总分按权重加权后 ROUND 1 位；等级四档。
 */
@Component
public class ScoreCalculator {

    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

    private final FitnessStandardService standardService;

    public ScoreCalculator(FitnessStandardService standardService) {
        this.standardService = standardService;
    }

    public ScoreResult calculate(Integer gender, String grade, ScoreRawDTO raw) {
        ScoreResult result = new ScoreResult();
        String genderCode = FitnessStandardService.genderCode(gender);

        // 1. BMI：保留 2 位入库，查表时由标准服务按 1 位小数处理
        BigDecimal bmi = null;
        if (raw.getHeight() != null && raw.getWeight() != null
                && raw.getHeight().compareTo(BigDecimal.ZERO) > 0) {
            double heightM = raw.getHeight().doubleValue() / 100.0;
            double bmiValue = Math.round(raw.getWeight().doubleValue() / (heightM * heightM) * 100.0) / 100.0;
            bmi = BigDecimal.valueOf(bmiValue).setScale(2, RoundingMode.HALF_UP);
            result.setBmi(bmi);
            result.setBmiScore(standardService.getScore(genderCode, grade, "bmi", bmi.doubleValue()));
            result.getItemScores().put("bmi", result.getBmiScore());
        } else {
            result.getMissingItems().add("bmi");
        }

        // 2. 耐力跑 mm:ss → 秒
        if (raw.getEnduranceRun() != null && !raw.getEnduranceRun().isBlank()) {
            int seconds = TimeFormatUtil.parseToSeconds(raw.getEnduranceRun());
            result.setEnduranceSeconds(seconds);
            result.setEnduranceScore(standardService.getScore(genderCode, grade, "enduranceRun", seconds));
            result.getItemScores().put("enduranceRun", result.getEnduranceScore());
        } else {
            result.getMissingItems().add("enduranceRun");
        }

        // 3. 其余单项（空值跳过计分，仅记录提示）
        applyItem(result, genderCode, grade, "vitalCapacity",
                raw.getVitalCapacity() == null ? null : raw.getVitalCapacity().doubleValue());
        applyItem(result, genderCode, grade, "run50m",
                raw.getRun50m() == null ? null : raw.getRun50m().doubleValue());
        applyItem(result, genderCode, grade, "standingJump",
                raw.getStandingJump() == null ? null : raw.getStandingJump().doubleValue());
        applyItem(result, genderCode, grade, "sitReach",
                raw.getSitReach() == null ? null : raw.getSitReach().doubleValue());
        applyItem(result, genderCode, grade, "strength",
                raw.getStrengthValue() == null ? null : raw.getStrengthValue().doubleValue());

        // 4. 总分 = Σ(单项得分 × 权重)，保留 1 位
        double sum = 0.0;
        int scored = 0;
        for (Map.Entry<String, StandardItemMeta> entry : standardService.getItems().entrySet()) {
            Integer score = result.getItemScores().get(entry.getKey());
            if (score != null) {
                sum += score * entry.getValue().getWeight();
                scored++;
            }
        }
        if (scored > 0) {
            BigDecimal total = BigDecimal.valueOf(sum).setScale(1, RoundingMode.HALF_UP);
            result.setTotalScore(total);
            result.setGradeLevel(gradeLevel(total));
        }
        return result;
    }

    private void applyItem(ScoreResult result, String gender, String grade, String item, Double value) {
        if (value == null) {
            result.getMissingItems().add(item);
            return;
        }
        Integer score = standardService.getScore(gender, grade, item, value);
        result.getItemScores().put(item, score);
        switch (item) {
            case "vitalCapacity" -> result.setVitalScore(score);
            case "run50m" -> result.setRun50Score(score);
            case "standingJump" -> result.setJumpScore(score);
            case "sitReach" -> result.setSitReachScore(score);
            case "strength" -> result.setStrengthScore(score);
            default -> {
            }
        }
    }

    /**
     * 等级：≥90 优秀，80~89.9 良好，60~79.9 及格，<60 不及格
     */
    public static String gradeLevel(BigDecimal total) {
        if (total == null) {
            return null;
        }
        if (total.compareTo(BigDecimal.valueOf(90)) >= 0) {
            return "优秀";
        }
        if (total.compareTo(BigDecimal.valueOf(80)) >= 0) {
            return "良好";
        }
        if (total.compareTo(BigDecimal.valueOf(60)) >= 0) {
            return "及格";
        }
        return "不及格";
    }
}
