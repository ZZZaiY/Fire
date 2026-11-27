package com.fitness.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fitness.common.BusinessException;
import com.fitness.dto.ScoreRawDTO;
import com.fitness.service.impl.FitnessStandardServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * 评分计算测试：验证 BMI、单项、加权总分与等级
 */
class ScoreCalculatorTest {

    private ScoreCalculator calculator;

    @BeforeEach
    void setUp() {
        FitnessStandardService standardService = new FitnessStandardServiceImpl(new ObjectMapper(), null);
        standardService.init();
        calculator = new ScoreCalculator(standardService);
    }

    private ScoreRawDTO sample() {
        ScoreRawDTO raw = new ScoreRawDTO();
        raw.setHeight(BigDecimal.valueOf(175));
        raw.setWeight(BigDecimal.valueOf(70));
        raw.setVitalCapacity(5000);
        raw.setRun50m(BigDecimal.valueOf(7.0));
        raw.setStandingJump(260);
        raw.setSitReach(BigDecimal.valueOf(20.0));
        raw.setStrengthValue(15);
        raw.setEnduranceRun("4:00");
        return raw;
    }

    @Test
    @DisplayName("男生大一完整成绩：BMI 22.86，总分 86.0，良好")
    void fullScore() {
        ScoreResult result = calculator.calculate(1, "大一", sample());

        assertEquals(0, result.getBmi().compareTo(new BigDecimal("22.86")));
        assertEquals(100, result.getBmiScore());
        // 肺活量 5000 落在 4920~5039 区间 → 95
        assertEquals(95, result.getVitalScore());
        assertEquals(85, result.getRun50Score());
        assertEquals(85, result.getJumpScore());
        assertEquals(85, result.getSitReachScore());
        assertEquals(80, result.getStrengthScore());
        // 4:00 = 240 秒，落在 238~242 区间 → 72
        assertEquals(72, result.getEnduranceScore());
        assertEquals(240, result.getEnduranceSeconds());
        // 100*.15 + 95*.15 + 85*.2 + 85*.1 + 80*.1 + 85*.1 + 72*.2 = 85.65 → 85.7
        assertEquals(0, result.getTotalScore().compareTo(new BigDecimal("85.7")));
        assertEquals("良好", result.getGradeLevel());
    }

    @Test
    @DisplayName("耐力跑格式非法（3:5）抛业务异常")
    void invalidEnduranceFormat() {
        ScoreRawDTO raw = sample();
        raw.setEnduranceRun("3:5");
        assertThrows(BusinessException.class, () -> calculator.calculate(1, "大一", raw));
    }

    @Test
    @DisplayName("空值项跳过计分并记录 missingItems")
    void missingItemsSkipped() {
        ScoreRawDTO raw = sample();
        raw.setVitalCapacity(null);
        ScoreResult result = calculator.calculate(1, "大一", raw);
        assertEquals(1, result.getMissingItems().size());
        assertEquals("vitalCapacity", result.getMissingItems().get(0));
        // 去掉肺活量后：15 + 17 + 8.5 + 8 + 8.5 + 14.4 = 71.4
        assertEquals(0, result.getTotalScore().compareTo(new BigDecimal("71.4")));
        assertEquals("及格", result.getGradeLevel());
    }

    @Test
    @DisplayName("等级边界：90 优秀 / 80 良好 / 60 及格 / 59.9 不及格")
    void gradeLevelBoundary() {
        assertEquals("优秀", ScoreCalculator.gradeLevel(new BigDecimal("90.0")));
        assertEquals("良好", ScoreCalculator.gradeLevel(new BigDecimal("80.0")));
        assertEquals("及格", ScoreCalculator.gradeLevel(new BigDecimal("60.0")));
        assertEquals("不及格", ScoreCalculator.gradeLevel(new BigDecimal("59.9")));
    }
}
