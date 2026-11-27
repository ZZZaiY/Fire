package com.fitness.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fitness.common.BusinessException;
import com.fitness.common.ResultCode;
import com.fitness.entity.ActionPlan;
import com.fitness.entity.FitnessRecord;
import com.fitness.mapper.ActionPlanMapper;
import com.fitness.mapper.FitnessRecordMapper;
import com.fitness.service.AnalysisService;
import com.fitness.service.PlanMatchService;
import com.fitness.vo.AnalysisItemVO;
import com.fitness.vo.PlanDetailVO;
import com.fitness.vo.PlanVO;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 运动方案匹配实现（执行书 6.4）。
 * 匹配顺序：薄弱项按 (60-score) 降序取前 3，逐项按 tag + 性别 + 分数区间查方案；
 * 某项查不到时降级为“综合”方案；最终最多 3 条且不重复。
 */
@Service
public class PlanMatchServiceImpl implements PlanMatchService {

    /** 单项 key → 方案 target_tag */
    private static final Map<String, String> TAG_MAPPING = new LinkedHashMap<>();
    private static final String TAG_ALL = "综合";
    private static final int MAX_PLANS = 3;

    static {
        TAG_MAPPING.put("bmi", "BMI");
        TAG_MAPPING.put("vitalCapacity", "肺活量");
        TAG_MAPPING.put("run50m", "50米");
        TAG_MAPPING.put("standingJump", "立定跳远");
        TAG_MAPPING.put("sitReach", "坐位体前屈");
        TAG_MAPPING.put("strength", "力量");
        TAG_MAPPING.put("enduranceRun", "耐力");
    }

    private final ActionPlanMapper actionPlanMapper;
    private final FitnessRecordMapper recordMapper;
    private final AnalysisService analysisService;

    public PlanMatchServiceImpl(ActionPlanMapper actionPlanMapper, FitnessRecordMapper recordMapper,
                                AnalysisService analysisService) {
        this.actionPlanMapper = actionPlanMapper;
        this.recordMapper = recordMapper;
        this.analysisService = analysisService;
    }

    @Override
    public List<PlanVO> matchPlans(Integer gender, List<AnalysisItemVO> items) {
        // 1. 提取薄弱项并按 (60-score) 降序，同分按得分升序、固定项顺序，保证稳定
        List<AnalysisItemVO> weakItems = new ArrayList<>();
        if (items != null) {
            for (AnalysisItemVO item : items) {
                if (item.getScore() != null && item.getScore() < 60) {
                    weakItems.add(item);
                }
            }
        }
        weakItems.sort(Comparator
                .comparingInt((AnalysisItemVO i) -> 60 - i.getScore()).reversed()
                .thenComparingInt(AnalysisItemVO::getScore)
                .thenComparingInt(i -> new ArrayList<>(TAG_MAPPING.keySet()).indexOf(i.getKey())));

        List<PlanVO> result = new ArrayList<>();
        Set<Long> usedIds = new HashSet<>();

        // 2. 无薄弱项：仅返回“综合”保持型方案
        if (weakItems.isEmpty()) {
            ActionPlan plan = findPlan(TAG_ALL, gender, 100);
            if (plan != null) {
                result.add(toVO(plan, 1, "无薄弱项，推荐保持型综合方案", false));
            }
            return result;
        }

        // 3. 逐项匹配，最多 3 条
        int priority = 1;
        for (AnalysisItemVO item : weakItems) {
            if (result.size() >= MAX_PLANS) {
                break;
            }
            String tag = TAG_MAPPING.get(item.getKey());
            ActionPlan plan = tag == null ? null : findPlan(tag, gender, item.getScore());
            boolean fallback = false;
            if (plan == null) {
                // 无匹配降级“综合”
                plan = findPlan(TAG_ALL, gender, item.getScore());
                fallback = true;
            }
            if (plan == null || !usedIds.add(plan.getId())) {
                continue;
            }
            String reason = (fallback ? "未找到专项方案，已降级综合方案：" : "薄弱项：")
                    + item.getName() + "（" + item.getScore() + " 分）";
            result.add(toVO(plan, priority++, reason, fallback));
        }
        return result;
    }

    @Override
    public List<PlanVO> listForStudent(Long studentId, Long recordId) {
        FitnessRecord record = resolveRecord(studentId, recordId);
        // 复用分析结果，保证薄弱项口径与分析接口完全一致
        List<AnalysisItemVO> items = analysisService.analyze(studentId, record.getId()).getItems();
        return matchPlans(record.getGender(), items);
    }

    @Override
    public PlanDetailVO detail(Long planId) {
        ActionPlan plan = actionPlanMapper.selectById(planId);
        if (plan == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "运动方案不存在");
        }
        PlanDetailVO vo = new PlanDetailVO();
        BeanUtils.copyProperties(plan, vo);
        vo.setWeeklyPlan(plan.getWeeklyPlan());
        vo.setPriority(1);
        return vo;
    }

    /** recordId 为空时取最新学年学期的成绩 */
    private FitnessRecord resolveRecord(Long studentId, Long recordId) {
        FitnessRecord record;
        if (recordId != null) {
            record = recordMapper.selectById(recordId);
            if (record == null) {
                throw new BusinessException(ResultCode.NOT_FOUND, "成绩记录不存在");
            }
            if (!record.getStudentId().equals(studentId)) {
                throw new BusinessException(ResultCode.FORBIDDEN, "无权查看他人成绩");
            }
            return record;
        }
        record = recordMapper.selectOne(new LambdaQueryWrapper<FitnessRecord>()
                .eq(FitnessRecord::getStudentId, studentId)
                .orderByDesc(FitnessRecord::getSchoolYear)
                .orderByDesc(FitnessRecord::getSemester)
                .orderByDesc(FitnessRecord::getId)
                .last("LIMIT 1"));
        if (record == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "暂无体测成绩，无法匹配运动方案");
        }
        return record;
    }

    /**
     * 按 tag + 性别 + 分数区间查询一条方案。
     * 性别取 MALE/FEMALE，同时兼容 ALL；区间为闭区间。
     */
    private ActionPlan findPlan(String tag, Integer gender, Integer score) {
        String genderValue = gender == null ? "ALL" : (gender == 1 ? "MALE" : gender == 2 ? "FEMALE" : "ALL");
        int scoreValue = score == null ? 100 : score;
        return actionPlanMapper.selectOne(new LambdaQueryWrapper<ActionPlan>()
                .eq(ActionPlan::getStatus, 1)
                .eq(ActionPlan::getTargetTag, tag)
                .and(w -> w.eq(ActionPlan::getGender, genderValue).or().eq(ActionPlan::getGender, "ALL"))
                .le(ActionPlan::getMinScore, scoreValue)
                .ge(ActionPlan::getMaxScore, scoreValue)
                .orderByAsc(ActionPlan::getId)
                .last("LIMIT 1"));
    }

    private PlanVO toVO(ActionPlan plan, int priority, String reason, boolean fallback) {
        PlanVO vo = new PlanVO();
        BeanUtils.copyProperties(plan, vo);
        vo.setPriority(priority);
        vo.setReason(reason);
        vo.setFallback(fallback);
        return vo;
    }
}
