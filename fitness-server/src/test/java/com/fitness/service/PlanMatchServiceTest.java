package com.fitness.service;

import com.fitness.entity.ActionPlan;
import com.fitness.mapper.ActionPlanMapper;
import com.fitness.mapper.FitnessRecordMapper;
import com.fitness.service.impl.PlanMatchServiceImpl;
import com.fitness.vo.AnalysisItemVO;
import com.fitness.vo.PlanVO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * 方案匹配单元测试（执行书 Sprint 4 自检：耐力 55 分 → 耐力方案 priority=1）
 */
@ExtendWith(MockitoExtension.class)
class PlanMatchServiceTest {

    @Mock
    private ActionPlanMapper actionPlanMapper;
    @Mock
    private FitnessRecordMapper recordMapper;
    @Mock
    private AnalysisService analysisService;

    private PlanMatchService planMatchService;

    @BeforeEach
    void setUp() {
        planMatchService = new PlanMatchServiceImpl(actionPlanMapper, recordMapper, analysisService);
    }

    @Test
    void enduranceWeakItemShouldMatchEndurancePlanWithTopPriority() {
        when(actionPlanMapper.selectOne(any())).thenReturn(plan(7L, "耐力跑提升计划", "耐力"));

        List<AnalysisItemVO> items = new ArrayList<>();
        items.add(new AnalysisItemVO("bmi", "BMI", 85));
        items.add(new AnalysisItemVO("enduranceRun", "耐力跑", 55));

        List<PlanVO> plans = planMatchService.matchPlans(1, items);

        assertEquals(1, plans.size());
        assertEquals(1, plans.get(0).getPriority());
        assertEquals("耐力跑提升计划", plans.get(0).getTitle());
        assertEquals("耐力", plans.get(0).getTargetTag());
        assertFalse(plans.get(0).isFallback());
    }

    @Test
    void noWeakItemShouldReturnComprehensivePlan() {
        when(actionPlanMapper.selectOne(any())).thenReturn(plan(8L, "体质综合保持方案", "综合"));

        List<AnalysisItemVO> items = List.of(
                new AnalysisItemVO("bmi", "BMI", 82),
                new AnalysisItemVO("enduranceRun", "耐力跑", 75));

        List<PlanVO> plans = planMatchService.matchPlans(2, items);

        assertEquals(1, plans.size());
        assertEquals(1, plans.get(0).getPriority());
        assertEquals("综合", plans.get(0).getTargetTag());
        assertTrue(plans.get(0).getReason().contains("保持型"));
    }

    @Test
    void unmatchedTagShouldFallbackToComprehensivePlan() {
        // 第一次查耐力方案为空，第二次降级查综合方案命中
        when(actionPlanMapper.selectOne(any()))
                .thenReturn(null)
                .thenReturn(plan(8L, "体质综合保持方案", "综合"));

        List<PlanVO> plans = planMatchService.matchPlans(1,
                List.of(new AnalysisItemVO("enduranceRun", "耐力跑", 55)));

        assertEquals(1, plans.size());
        assertEquals("综合", plans.get(0).getTargetTag());
        assertTrue(plans.get(0).isFallback());
        assertTrue(plans.get(0).getReason().contains("降级"));
    }

    @Test
    void shouldReturnAtMostThreePlansOrderedByPriority() {
        when(actionPlanMapper.selectOne(any()))
                .thenReturn(plan(1L, "耐力跑提升计划", "耐力"))
                .thenReturn(plan(2L, "体重控制与有氧燃脂计划", "BMI"))
                .thenReturn(plan(3L, "肺活量提升呼吸训练计划", "肺活量"));

        List<AnalysisItemVO> items = List.of(
                new AnalysisItemVO("enduranceRun", "耐力跑", 50),
                new AnalysisItemVO("bmi", "BMI", 55),
                new AnalysisItemVO("vitalCapacity", "肺活量", 58),
                new AnalysisItemVO("strength", "力量", 59));

        List<PlanVO> plans = planMatchService.matchPlans(1, items);

        assertEquals(3, plans.size());
        assertEquals(1, plans.get(0).getPriority());
        assertEquals(2, plans.get(1).getPriority());
        assertEquals(3, plans.get(2).getPriority());
        assertEquals("耐力", plans.get(0).getTargetTag());
    }

    private ActionPlan plan(Long id, String title, String tag) {
        ActionPlan plan = new ActionPlan();
        plan.setId(id);
        plan.setTitle(title);
        plan.setTargetTag(tag);
        plan.setGender("ALL");
        plan.setMinScore(0);
        plan.setMaxScore(100);
        plan.setStatus(1);
        return plan;
    }
}
