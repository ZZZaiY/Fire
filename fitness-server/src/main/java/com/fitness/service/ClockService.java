package com.fitness.service;

import com.fitness.common.PageResult;
import com.fitness.dto.ClockDTO;
import com.fitness.vo.AdminClockStatVO;
import com.fitness.vo.AdminClockVO;
import com.fitness.vo.ClockRecordVO;
import com.fitness.vo.ClockStatVO;

import java.time.LocalDate;

/**
 * 打卡服务（接口 #13–#15、#32–#33）
 */
public interface ClockService {

    /** #13 学生打卡：Redis SETNX + 唯一索引双重幂等 */
    ClockRecordVO clock(Long studentId, ClockDTO dto);

    /** #14 学生打卡记录（分页，可按日期区间） */
    PageResult<ClockRecordVO> pageRecords(Long studentId, LocalDate startDate, LocalDate endDate,
                                          long pageNum, long pageSize);

    /** #15 学生打卡统计 */
    ClockStatVO stat(Long studentId);

    /** #32 教师端打卡记录（分页，可按关键字/学号/班级/日期区间） */
    PageResult<AdminClockVO> adminPage(String keyword, String studentNo, String className, LocalDate startDate,
                                       LocalDate endDate, long pageNum, long pageSize);

    /** #33 教师端打卡统计（总量 + 班级维度） */
    AdminClockStatVO adminStat();
}
