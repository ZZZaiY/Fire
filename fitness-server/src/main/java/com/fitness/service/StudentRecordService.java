package com.fitness.service;

import com.fitness.common.PageResult;
import com.fitness.vo.FitnessRecordVO;
import com.fitness.vo.TrendVO;

import java.util.List;

/**
 * 学生端成绩查询服务（#7–#9）
 */
public interface StudentRecordService {

    PageResult<FitnessRecordVO> pageRecords(Long studentId, String schoolYear, Integer semester,
                                            long pageNum, long pageSize);

    FitnessRecordVO detail(Long studentId, Long recordId);

    List<TrendVO> trend(Long studentId);
}
