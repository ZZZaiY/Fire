package com.fitness.service;

import com.fitness.vo.ClassStatVO;
import com.fitness.vo.GradeStatVO;
import com.fitness.vo.OverviewVO;

import java.util.List;

/**
 * 教师端统计（接口 #29–#31），结果缓存 10 分钟
 */
public interface StatService {

    /** #29 全校概览；schoolYear 为空时取最近学年 */
    OverviewVO overview(String schoolYear);

    /** #30 班级统计；schoolYear 为空时取最近学年 */
    List<ClassStatVO> classStats(String schoolYear);

    /** #31 年级统计；schoolYear 为空时取最近学年 */
    List<GradeStatVO> gradeStats(String schoolYear);
}
