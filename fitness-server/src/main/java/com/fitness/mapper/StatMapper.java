package com.fitness.mapper;

import com.fitness.vo.ClassStatVO;
import com.fitness.vo.GradeDistributionVO;
import com.fitness.vo.GradeStatVO;
import com.fitness.vo.LevelDistributionVO;
import com.fitness.vo.OverviewVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 统计查询 Mapper，SQL 见 resources/mapper/StatMapper.xml。
 * 所有统计均按成绩记录的快照字段（grade/class_name/college）分组。
 */
@Mapper
public interface StatMapper {

    /** 最近一个有成绩数据的学年 */
    String selectLatestSchoolYear();

    OverviewVO selectOverview(@Param("schoolYear") String schoolYear);

    /** 学生总数（t_student 全量） */
    long selectStudentTotal();

    /** 该学年已体测学生数（不同 student_id） */
    long selectTestedCount(@Param("schoolYear") String schoolYear);

    /** 成绩等级分布：按 grade_level 直接计数，同一学生取最新一条去重 */
    LevelDistributionVO selectLevelDistribution(@Param("schoolYear") String schoolYear);

    List<ClassStatVO> selectClassStats(@Param("schoolYear") String schoolYear);

    List<GradeStatVO> selectGradeStats(@Param("schoolYear") String schoolYear);

    /** 年级分布（按快照 grade 分组） */
    List<GradeDistributionVO> selectGradeDistribution(@Param("schoolYear") String schoolYear);
}
