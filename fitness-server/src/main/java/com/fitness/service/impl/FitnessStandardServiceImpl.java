package com.fitness.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fitness.service.FitnessStandardService;
import com.fitness.service.ScoreRange;
import com.fitness.service.StandardItemMeta;
import com.fitness.util.RedisKeyUtil;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 评分标准实现：JSON 配置化，支持 Redis 永久缓存。
 * 查表规则：
 * 1) BMI 先 ROUND(bmi,1) 再查；
 * 2) 优先精确命中区间；
 * 3) 区间存在空隙时取距离最近的区间，距离相同取较低分（保守评分）。
 */
@Service
public class FitnessStandardServiceImpl implements FitnessStandardService {

    private static final Logger log = LoggerFactory.getLogger(FitnessStandardServiceImpl.class);

    private final ObjectMapper objectMapper;
    private final StringRedisTemplate redisTemplate;

    @Value("${fitness.standard.location:classpath:standard/fitness-standard-2014.json}")
    private String location = "classpath:standard/fitness-standard-2014.json";

    private String version;
    private Map<String, String> gradeMapping = new HashMap<>();
    private Map<String, StandardItemMeta> items = new LinkedHashMap<>();
    /** gender → grade → item → 区间列表（按得分降序） */
    private Map<String, Map<String, Map<String, List<ScoreRange>>>> tables = new HashMap<>();

    public FitnessStandardServiceImpl(ObjectMapper objectMapper, StringRedisTemplate redisTemplate) {
        this.objectMapper = objectMapper;
        this.redisTemplate = redisTemplate;
    }

    @Override
    @PostConstruct
    public void init() {
        // 1. 优先读 Redis 缓存
        if (redisTemplate != null) {
            try {
                String cached = redisTemplate.opsForValue().get(RedisKeyUtil.STANDARD_2014);
                if (cached != null && !cached.isBlank()) {
                    parse(cached);
                    log.info("评分标准已从 Redis 加载，version={}", version);
                    return;
                }
            } catch (Exception e) {
                log.warn("Redis 不可用，评分标准改从 classpath 加载：{}", e.getMessage());
            }
        }
        // 2. 回落 classpath
        String json = readFromClasspath();
        parse(json);
        if (redisTemplate != null) {
            try {
                redisTemplate.opsForValue().set(RedisKeyUtil.STANDARD_2014, json);
            } catch (Exception e) {
                log.warn("评分标准写入 Redis 失败：{}", e.getMessage());
            }
        }
        log.info("评分标准已从 classpath 加载，version={}", version);
    }

    private String readFromClasspath() {
        String path = location.startsWith("classpath:") ? location.substring("classpath:".length()) : location;
        try (InputStream in = new ClassPathResource(path).getInputStream()) {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (Exception e) {
            throw new IllegalStateException("评分标准文件加载失败：" + location, e);
        }
    }

    private void parse(String json) {
        try {
            JsonNode root = objectMapper.readTree(json);
            this.version = root.path("version").asText();

            Map<String, String> mapping = new HashMap<>();
            root.path("gradeMapping").fields().forEachRemaining(e -> mapping.put(e.getKey(), e.getValue().asText()));
            this.gradeMapping = mapping;

            Map<String, StandardItemMeta> itemMap = new LinkedHashMap<>();
            root.path("items").fields().forEachRemaining(e -> itemMap.put(e.getKey(),
                    new StandardItemMeta(e.getValue().path("weight").asDouble(),
                            e.getValue().path("type").asText())));
            this.items = Collections.unmodifiableMap(itemMap);

            Map<String, Map<String, Map<String, List<ScoreRange>>>> tableMap = new HashMap<>();
            root.path("tables").fields().forEachRemaining(genderNode -> {
                Map<String, Map<String, List<ScoreRange>>> gradeMap = new HashMap<>();
                genderNode.getValue().fields().forEachRemaining(gradeNode -> {
                    Map<String, List<ScoreRange>> itemMap2 = new HashMap<>();
                    gradeNode.getValue().fields().forEachRemaining(itemNode -> {
                        List<ScoreRange> ranges = new java.util.ArrayList<>();
                        for (JsonNode range : itemNode.getValue()) {
                            ranges.add(new ScoreRange(range.path("min").asDouble(),
                                    range.path("max").asDouble(), range.path("score").asInt()));
                        }
                        // 按得分降序，保证精确命中时优先返回高分区间
                        ranges.sort(Comparator.comparingInt(ScoreRange::getScore).reversed());
                        itemMap2.put(itemNode.getKey(), ranges);
                    });
                    gradeMap.put(gradeNode.getKey(), itemMap2);
                });
                tableMap.put(genderNode.getKey(), gradeMap);
            });
            this.tables = tableMap;
        } catch (Exception e) {
            throw new IllegalStateException("评分标准 JSON 解析失败", e);
        }
    }

    @Override
    public Integer getScore(String gender, String grade, String item, double value) {
        String mappedGrade = mapGrade(grade);
        Map<String, Map<String, List<ScoreRange>>> genderTable = tables.get(gender);
        if (genderTable == null) {
            return null;
        }
        Map<String, List<ScoreRange>> gradeTable = genderTable.get(mappedGrade);
        if (gradeTable == null) {
            return null;
        }
        List<ScoreRange> ranges = gradeTable.get(item);
        if (ranges == null || ranges.isEmpty()) {
            return null;
        }

        // BMI 查表前四舍五入到 1 位小数（如 17.85 → 17.9，命中 100 分区间）
        double target = "bmi".equals(item)
                ? BigDecimal.valueOf(value).setScale(1, RoundingMode.HALF_UP).doubleValue()
                : value;

        for (ScoreRange range : ranges) {
            if (target >= range.getMin() && target <= range.getMax()) {
                return range.getScore();
            }
        }

        // 未命中（区间空隙或越界）：取距离最近的区间，距离相同取较低分
        ScoreRange best = null;
        double bestDistance = Double.MAX_VALUE;
        for (ScoreRange range : ranges) {
            double distance;
            if (target < range.getMin()) {
                distance = range.getMin() - target;
            } else if (target > range.getMax()) {
                distance = target - range.getMax();
            } else {
                distance = 0;
            }
            if (distance < bestDistance - 1e-9
                    || (Math.abs(distance - bestDistance) < 1e-9 && best != null && range.getScore() < best.getScore())) {
                best = range;
                bestDistance = distance;
            }
        }
        return best == null ? null : best.getScore();
    }

    @Override
    public Map<String, StandardItemMeta> getItems() {
        return items;
    }

    @Override
    public String mapGrade(String grade) {
        if (grade == null) {
            return null;
        }
        return gradeMapping.getOrDefault(grade, grade);
    }
}
