package com.fitness.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fitness.service.impl.FitnessStandardServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

/**
 * 评分标准加载与查表测试（不依赖 Spring / MySQL / Redis）
 */
class FitnessStandardServiceTest {

    private FitnessStandardService standardService;

    @BeforeEach
    void setUp() {
        // redisTemplate 传 null，验证 classpath 回落逻辑
        standardService = new FitnessStandardServiceImpl(new ObjectMapper(), null);
        standardService.init();
    }

    @Test
    @DisplayName("男生大一肺活量：5040→100，3100→60")
    void vitalCapacityScore() {
        assertEquals(100, standardService.getScore("MALE", "大一", "vitalCapacity", 5040));
        assertEquals(60, standardService.getScore("MALE", "大一", "vitalCapacity", 3100));
    }

    @Test
    @DisplayName("BMI 17.85 先 ROUND 到 17.9，不落空且得 100 分")
    void bmiRounding() {
        assertEquals(100, standardService.getScore("MALE", "大一", "bmi", 17.85));
    }

    @Test
    @DisplayName("男生大一耐力跑 268 秒（4:28）得 60 分")
    void enduranceScore() {
        assertEquals(60, standardService.getScore("MALE", "大一", "enduranceRun", 268));
    }

    @Test
    @DisplayName("大三/大四映射到大二标准；大二数据已补齐且不同于大一")
    void gradeMappingAndGradeTwoData() {
        Integer gradeTwo = standardService.getScore("MALE", "大二", "vitalCapacity", 5040);
        Integer gradeThree = standardService.getScore("MALE", "大三", "vitalCapacity", 5040);
        Integer gradeFour = standardService.getScore("MALE", "大四", "vitalCapacity", 5040);
        assertNotNull(gradeTwo);
        assertEquals(gradeTwo, gradeThree);
        assertEquals(gradeTwo, gradeFour);
        assertNotEquals(gradeTwo, standardService.getScore("MALE", "大一", "vitalCapacity", 5040));
    }

    @Test
    @DisplayName("区间空隙取最近档位，不返回 null")
    void gapFallsBackToNearestRange() {
        assertNotNull(standardService.getScore("MALE", "大一", "run50m", 7.2));
    }

    @Test
    @DisplayName("项目权重合计为 1，共 7 项")
    void weights() {
        double sum = standardService.getItems().values().stream()
                .mapToDouble(StandardItemMeta::getWeight).sum();
        assertEquals(1.0, sum, 1e-9);
        assertEquals(7, standardService.getItems().size());
    }

    @Test
    @DisplayName("缺失性别/项目时返回 null")
    void unknownReturnsNull() {
        assertNull(standardService.getScore("UNKNOWN", "大一", "bmi", 20));
        assertNull(standardService.getScore("MALE", "大一", "unknownItem", 1));
    }
}
