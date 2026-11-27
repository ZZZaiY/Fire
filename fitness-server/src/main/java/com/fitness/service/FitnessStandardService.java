package com.fitness.service;

import java.util.Map;

/**
 * 配置化评分标准服务：读取 fitness-standard-2014.json，禁止把评分硬编码在 if-else 中。
 */
public interface FitnessStandardService {

    /**
     * 加载评分表（优先 Redis 缓存，失效时回落到 classpath 文件）
     */
    void init();

    /**
     * 查询单项得分
     *
     * @param gender MALE / FEMALE
     * @param grade  年级（大三/大四由 gradeMapping 映射）
     * @param item   项目 key：bmi/vitalCapacity/run50m/sitReach/standingJump/strength/enduranceRun
     * @param value  测量值（耐力跑为秒，BMI 内部按 1 位小数查表）
     * @return 得分；无法匹配时返回 null
     */
    Integer getScore(String gender, String grade, String item, double value);

    /**
     * 项目权重与方向
     */
    Map<String, StandardItemMeta> getItems();

    /**
     * 年级映射：大三/大四 → 大二
     */
    String mapGrade(String grade);

    /**
     * 性别编码转换：1 → MALE，其余 → FEMALE
     */
    static String genderCode(Integer gender) {
        return gender != null && gender == 1 ? "MALE" : "FEMALE";
    }
}
