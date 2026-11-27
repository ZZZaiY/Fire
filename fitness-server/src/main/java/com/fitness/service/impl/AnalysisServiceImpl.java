package com.fitness.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fitness.common.BusinessException;
import com.fitness.common.ResultCode;
import com.fitness.entity.FitnessRecord;
import com.fitness.mapper.FitnessRecordMapper;
import com.fitness.service.AnalysisService;
import com.fitness.util.RedisKeyUtil;
import com.fitness.vo.AnalysisItemVO;
import com.fitness.vo.AnalysisVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * 体质分析实现（执行书 6.3）：
 * 1. 单项 <60 为薄弱项，按 (60-score) 降序；
 * 2. 60~70 为待提升项；
 * 3. 无薄弱项时给出“保持型综合方案”结论；
 * 4. 结果缓存 60 分钟，成绩修改/删除时由 ScoreManageService 清除。
 */
@Service
public class AnalysisServiceImpl implements AnalysisService {

    private static final Logger log = LoggerFactory.getLogger(AnalysisServiceImpl.class);
    private static final Duration CACHE_TTL = Duration.ofMinutes(60);
    /** 单项展示顺序，与评分表保持一致 */
    private static final Map<String, String> ITEM_NAMES = new LinkedHashMap<>();
    private static final Map<String, String> SUGGESTIONS = new LinkedHashMap<>();

    static {
        ITEM_NAMES.put("bmi", "BMI");
        ITEM_NAMES.put("vitalCapacity", "肺活量");
        ITEM_NAMES.put("run50m", "50米跑");
        ITEM_NAMES.put("standingJump", "立定跳远");
        ITEM_NAMES.put("sitReach", "坐位体前屈");
        ITEM_NAMES.put("strength", "力量");
        ITEM_NAMES.put("enduranceRun", "耐力跑");

        SUGGESTIONS.put("bmi", "BMI 偏高或偏低，建议调整饮食结构，并保持每周 3 次以上有氧运动。");
        SUGGESTIONS.put("vitalCapacity", "肺活量偏低，建议进行腹式呼吸、缩唇呼吸与有氧耐力训练。");
        SUGGESTIONS.put("run50m", "50 米跑成绩偏低，建议加强起跑技术、步频与短距离加速练习。");
        SUGGESTIONS.put("standingJump", "立定跳远成绩偏低，建议加强下肢爆发力与核心稳定性训练。");
        SUGGESTIONS.put("sitReach", "柔韧性不足，建议每天进行腘绳肌、髋部与腰背的静态拉伸。");
        SUGGESTIONS.put("strength", "力量素质偏弱，建议进行引体向上/仰卧起坐、俯卧撑与平板支撑练习。");
        SUGGESTIONS.put("enduranceRun", "耐力跑成绩偏低，建议从低强度慢跑开始，循序渐进提升有氧能力。");
    }

    private final FitnessRecordMapper recordMapper;
    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;

    public AnalysisServiceImpl(FitnessRecordMapper recordMapper, StringRedisTemplate redisTemplate,
                               ObjectMapper objectMapper) {
        this.recordMapper = recordMapper;
        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
    }

    @Override
    public AnalysisVO analyze(Long studentId, Long recordId) {
        // 1. 优先读缓存
        String cacheKey = RedisKeyUtil.analysis(recordId);
        try {
            String cached = redisTemplate.opsForValue().get(cacheKey);
            if (cached != null) {
                return objectMapper.readValue(cached, AnalysisVO.class);
            }
        } catch (Exception e) {
            // 缓存异常不影响主流程，降级为实时计算
            log.warn("读取体质分析缓存失败，recordId={}，原因={}", recordId, e.getMessage());
        }

        // 2. 查询成绩并校验归属，防止越权查看他人分析
        FitnessRecord record = recordMapper.selectById(recordId);
        if (record == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "成绩记录不存在");
        }
        if (!record.getStudentId().equals(studentId)) {
            throw new BusinessException(ResultCode.FORBIDDEN, "无权查看他人成绩分析");
        }

        AnalysisVO vo = buildAnalysis(record);

        // 3. 写缓存
        try {
            redisTemplate.opsForValue().set(cacheKey, objectMapper.writeValueAsString(vo), CACHE_TTL);
        } catch (Exception e) {
            log.warn("写入体质分析缓存失败，recordId={}，原因={}", recordId, e.getMessage());
        }
        return vo;
    }

    private AnalysisVO buildAnalysis(FitnessRecord record) {
        AnalysisVO vo = new AnalysisVO();
        vo.setRecordId(record.getId());
        vo.setStudentNo(record.getStudentNo());
        vo.setSchoolYear(record.getSchoolYear());
        vo.setSemester(record.getSemester());
        vo.setTotalScore(record.getTotalScore());
        vo.setGradeLevel(record.getGradeLevel());

        Map<String, Function<FitnessRecord, Integer>> scoreGetters = new LinkedHashMap<>();
        scoreGetters.put("bmi", FitnessRecord::getBmiScore);
        scoreGetters.put("vitalCapacity", FitnessRecord::getVitalScore);
        scoreGetters.put("run50m", FitnessRecord::getRun50Score);
        scoreGetters.put("standingJump", FitnessRecord::getJumpScore);
        scoreGetters.put("sitReach", FitnessRecord::getSitReachScore);
        scoreGetters.put("strength", FitnessRecord::getStrengthScore);
        scoreGetters.put("enduranceRun", FitnessRecord::getEnduranceScore);

        List<AnalysisItemVO> items = new ArrayList<>();
        List<AnalysisItemVO> weakItems = new ArrayList<>();
        List<AnalysisItemVO> improveItems = new ArrayList<>();
        List<String> missing = new ArrayList<>();
        scoreGetters.forEach((key, getter) -> {
            AnalysisItemVO item = new AnalysisItemVO(key, ITEM_NAMES.get(key), getter.apply(record));
            items.add(item);
            if (item.getScore() == null) {
                missing.add(item.getName());
            } else if (item.isWeak()) {
                weakItems.add(item);
            } else if (item.isImprove()) {
                improveItems.add(item);
            }
        });

        // 薄弱项按 (60-score) 降序；差值相同则得分低者在前，再按固定项顺序，保证结果稳定
        List<String> orderKeys = new ArrayList<>(ITEM_NAMES.keySet());
        weakItems.sort(Comparator
                .comparingInt((AnalysisItemVO i) -> 60 - i.getScore()).reversed()
                .thenComparingInt(AnalysisItemVO::getScore)
                .thenComparingInt(i -> orderKeys.indexOf(i.getKey())));

        vo.setItems(items);
        vo.setWeakItems(weakItems);
        vo.setImproveItems(improveItems);
        vo.setSuggestions(buildSuggestions(weakItems, improveItems, missing));
        vo.setSummary(buildSummary(weakItems, improveItems));
        return vo;
    }

    private List<String> buildSuggestions(List<AnalysisItemVO> weakItems, List<AnalysisItemVO> improveItems,
                                          List<String> missing) {
        List<String> suggestions = new ArrayList<>();
        for (AnalysisItemVO item : weakItems) {
            suggestions.add(SUGGESTIONS.getOrDefault(item.getKey(),
                    item.getName() + "成绩偏低，建议加强针对性训练。"));
        }
        for (AnalysisItemVO item : improveItems) {
            suggestions.add(item.getName() + "接近及格线，建议保持训练频率，争取达到良好水平。");
        }
        if (!missing.isEmpty()) {
            suggestions.add("以下项目缺少成绩，建议补测后重新分析：" + String.join("、", missing) + "。");
        }
        if (suggestions.isEmpty()) {
            suggestions.add("各项成绩均在良好以上，建议保持每周 3 次以上运动，注意作息与营养均衡。");
        }
        return suggestions;
    }

    private String buildSummary(List<AnalysisItemVO> weakItems, List<AnalysisItemVO> improveItems) {
        if (weakItems.isEmpty()) {
            if (improveItems.isEmpty()) {
                // 无薄弱项：给出保持型综合方案结论
                return "本次体测无薄弱项，建议执行保持型综合方案，继续保持良好运动习惯。";
            }
            return "本次体测无薄弱项，" + improveItems.size() + " 项接近及格线，建议针对待提升项巩固训练。";
        }
        AnalysisItemVO top = weakItems.get(0);
        return "本次体测共 " + weakItems.size() + " 项薄弱，最需改善的是" + top.getName()
                + "（" + top.getScore() + " 分），建议优先执行对应运动方案。";
    }
}
