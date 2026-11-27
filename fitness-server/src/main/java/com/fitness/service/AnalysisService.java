package com.fitness.service;

import com.fitness.vo.AnalysisVO;

/**
 * 体质分析（接口 #10）
 */
public interface AnalysisService {

    /**
     * 分析指定成绩记录，结果缓存 60 分钟
     *
     * @param studentId 当前登录学生ID（用于越权校验）
     * @param recordId  成绩记录ID
     */
    AnalysisVO analyze(Long studentId, Long recordId);
}
