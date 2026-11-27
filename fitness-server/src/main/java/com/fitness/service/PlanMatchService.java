package com.fitness.service;

import com.fitness.vo.AnalysisItemVO;
import com.fitness.vo.PlanDetailVO;
import com.fitness.vo.PlanVO;

import java.util.List;

/**
 * 运动方案匹配（接口 #11、#12）
 */
public interface PlanMatchService {

    /**
     * 按薄弱项匹配方案（执行书 6.4）：薄弱项 top3 → tag，按性别 + 分数区间查询；
     * 无匹配降级“综合”；最多返回 3 条。
     *
     * @param gender 1 男 2 女，其他按 ALL 处理
     * @param items  体质分析单项列表（可乱序，方法内部按 (60-score) 降序取前 3）
     */
    List<PlanVO> matchPlans(Integer gender, List<AnalysisItemVO> items);

    /**
     * 学生方案列表：recordId 为空时取该生最新一条成绩进行分析
     */
    List<PlanVO> listForStudent(Long studentId, Long recordId);

    /**
     * 方案详情（含周计划）
     */
    PlanDetailVO detail(Long planId);
}
