package com.fitness.util;

import java.time.LocalDate;

/**
 * Redis Key 统一生成器（执行书第 4 章）。
 * 清理缓存必须使用 SCAN，禁止 KEYS。
 */
public final class RedisKeyUtil {

    private RedisKeyUtil() {
    }

    /** Token 版本号，永久 */
    public static String tokenVer(String role, Long userId) {
        return "fitness:token:ver:" + role + ":" + userId;
    }

    /** 登录失败计数（账号），10 分钟 */
    public static String loginFailUser(String username) {
        return "fitness:login:fail:user:" + username;
    }

    /** 登录失败计数（IP），1 分钟 */
    public static String loginFailIp(String ip) {
        return "fitness:login:fail:ip:" + ip;
    }

    /** 体质分析缓存，60 分钟 */
    public static String analysis(Long recordId) {
        return "fitness:analysis:" + recordId;
    }

    /** 班级统计缓存，10 分钟 */
    public static String statClass(String schoolYear, String className) {
        return "fitness:stat:class:" + schoolYear + ":" + className;
    }

    /** 年级统计缓存，10 分钟 */
    public static String statGrade(String schoolYear, String grade) {
        return "fitness:stat:grade:" + schoolYear + ":" + grade;
    }

    /** 全校概览缓存，10 分钟（沿用 stat:* 前缀，便于成绩变更时统一清理） */
    public static String statOverview(String schoolYear) {
        return "fitness:stat:overview:" + schoolYear;
    }

    /** 打卡锁，10 秒 */
    public static String clockLock(Long studentId, Long planId, LocalDate date) {
        return "fitness:lock:clock:" + studentId + ":" + planId + ":" + date;
    }

    /** 评分标准缓存，永久 */
    public static final String STANDARD_2014 = "fitness:standard:2014";

    /** 统计缓存扫描模式（SCAN 使用） */
    public static final String STAT_PATTERN = "fitness:stat:*";
}
