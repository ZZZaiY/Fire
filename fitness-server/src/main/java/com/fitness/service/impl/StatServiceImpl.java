package com.fitness.service.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fitness.common.BusinessException;
import com.fitness.common.ResultCode;
import com.fitness.mapper.ClockRecordMapper;
import com.fitness.mapper.StatMapper;
import com.fitness.service.StatService;
import com.fitness.util.RedisKeyUtil;
import com.fitness.vo.ClassStatVO;
import com.fitness.vo.GradeDistributionVO;
import com.fitness.vo.GradeStatVO;
import com.fitness.vo.LevelDistributionVO;
import com.fitness.vo.OverviewVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.List;

/**
 * 教师端统计实现（执行书 4、6.7）：
 * 1. 全部按成绩快照字段 GROUP BY（学生转班/改年级不影响历史统计）；
 * 2. 班级/年级/概览分别缓存 10 分钟；
 * 3. 成绩增删改由 ScoreManageServiceImpl 通过 SCAN fitness:stat:* 统一清理。
 */
@Service
public class StatServiceImpl implements StatService {

    private static final Logger log = LoggerFactory.getLogger(StatServiceImpl.class);
    private static final Duration CACHE_TTL = Duration.ofMinutes(10);

    private final StatMapper statMapper;
    private final ClockRecordMapper clockRecordMapper;
    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;

    public StatServiceImpl(StatMapper statMapper, ClockRecordMapper clockRecordMapper,
                           StringRedisTemplate redisTemplate, ObjectMapper objectMapper) {
        this.statMapper = statMapper;
        this.clockRecordMapper = clockRecordMapper;
        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
    }

    @Override
    public OverviewVO overview(String schoolYear) {
        String year = resolveYear(schoolYear);
        String cacheKey = RedisKeyUtil.statOverview(year);
        OverviewVO cached = readCache(cacheKey, new TypeReference<>() {
        });
        // 旧版本缓存（无 levelDistribution）视为未命中，按新契约重新聚合
        if (cached != null && cached.getLevelDistribution() != null) {
            cached.setClockTotal(clockRecordMapper.selectCount(null));
            return cached;
        }
        OverviewVO vo = statMapper.selectOverview(year);
        if (vo == null) {
            vo = new OverviewVO();
        }
        vo.setSchoolYear(year);

        // 学生总数 / 已体测人数 / 未体测人数
        long studentTotal = statMapper.selectStudentTotal();
        long testedCount = statMapper.selectTestedCount(year);
        vo.setStudentTotal(studentTotal);
        vo.setTestedCount(testedCount);
        vo.setUntestedCount(Math.max(0, studentTotal - testedCount));

        // 等级分布：grade_level 直接计数，按学生去重，四档之和 = testedCount
        LevelDistributionVO levels = statMapper.selectLevelDistribution(year);
        if (levels == null) {
            levels = new LevelDistributionVO();
        }
        vo.setLevelDistribution(levels);

        fillOverviewRates(vo, testedCount);
        List<GradeDistributionVO> distribution = statMapper.selectGradeDistribution(year);
        OverviewVO summary = vo;
        distribution.forEach(item -> item.setRate(ratio(item.getCount(), summary.getTestedCount())));
        vo.setGradeDistribution(distribution);
        vo.setClockTotal(clockRecordMapper.selectCount(null));
        writeCache(cacheKey, vo);
        return vo;
    }

    @Override
    public List<ClassStatVO> classStats(String schoolYear) {
        String year = resolveYear(schoolYear);
        // 列表整体缓存；className 维度固定为 ALL，与执行书 key 结构保持一致
        String cacheKey = RedisKeyUtil.statClass(year, "ALL");
        List<ClassStatVO> cached = readCache(cacheKey, new TypeReference<>() {
        });
        if (cached != null) {
            return cached;
        }
        List<ClassStatVO> list = statMapper.selectClassStats(year);
        list.forEach(v -> {
            v.setExcellentRate(rate(v.getExcellentCount(), v.getRecordCount()));
            // 优良率 = 优秀 + 良好
            v.setGoodRate(rate(v.getExcellentCount() + v.getGoodCount(), v.getRecordCount()));
            // 及格率 = 优秀 + 良好 + 及格（及格及以上）
            v.setPassRate(rate(v.getExcellentCount() + v.getGoodCount() + v.getPassCount(),
                    v.getRecordCount()));
            v.setFailRate(rate(v.getFailCount(), v.getRecordCount()));
        });
        writeCache(cacheKey, list);
        return list;
    }

    @Override
    public List<GradeStatVO> gradeStats(String schoolYear) {
        String year = resolveYear(schoolYear);
        String cacheKey = RedisKeyUtil.statGrade(year, "ALL");
        List<GradeStatVO> cached = readCache(cacheKey, new TypeReference<>() {
        });
        if (cached != null) {
            return cached;
        }
        List<GradeStatVO> list = statMapper.selectGradeStats(year);
        list.forEach(v -> {
            v.setExcellentRate(rate(v.getExcellentCount(), v.getRecordCount()));
            v.setGoodRate(rate(v.getExcellentCount() + v.getGoodCount(), v.getRecordCount()));
            v.setPassRate(rate(v.getExcellentCount() + v.getGoodCount() + v.getPassCount(),
                    v.getRecordCount()));
            v.setFailRate(rate(v.getFailCount(), v.getRecordCount()));
        });
        writeCache(cacheKey, list);
        return list;
    }

    /** #29 概览比率：分母为已体测人数，0~1 小数保留 2 位 */
    private void fillOverviewRates(OverviewVO vo, long testedCount) {
        LevelDistributionVO levels = vo.getLevelDistribution();
        vo.setExcellentRate(ratio(levels.getExcellent(), testedCount));
        vo.setGoodRate(ratio(levels.getGood(), testedCount));
        // 及格率 = 优秀 + 良好 + 及格（及格及以上）
        vo.setPassRate(ratio(levels.getExcellent() + levels.getGood() + levels.getPass(), testedCount));
        vo.setFailRate(ratio(levels.getFail(), testedCount));
    }

    /** 0~1 比例，保留 2 位小数（#29） */
    private double ratio(long count, long total) {
        if (total <= 0) {
            return 0.0;
        }
        return Math.round(count * 100.0 / total) / 100.0;
    }

    /** 百分比保留 1 位小数（#30/#31 保持 0~100 口径不变） */
    private double rate(long count, long total) {
        if (total <= 0) {
            return 0.0;
        }
        return Math.round(count * 1000.0 / total) / 10.0;
    }

    /** 未指定学年时取最近有数据的学年 */
    private String resolveYear(String schoolYear) {
        if (schoolYear != null && !schoolYear.isBlank()) {
            return schoolYear.trim();
        }
        String latest = statMapper.selectLatestSchoolYear();
        if (latest == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "暂无体测数据");
        }
        return latest;
    }

    private <T> T readCache(String key, TypeReference<T> type) {
        try {
            String json = redisTemplate.opsForValue().get(key);
            if (json != null) {
                return objectMapper.readValue(json, type);
            }
        } catch (Exception e) {
            log.warn("读取统计缓存失败，key={}，原因={}", key, e.getMessage());
        }
        return null;
    }

    private void writeCache(String key, Object value) {
        try {
            redisTemplate.opsForValue().set(key, objectMapper.writeValueAsString(value), CACHE_TTL);
        } catch (Exception e) {
            log.warn("写入统计缓存失败，key={}，原因={}", key, e.getMessage());
        }
    }
}
