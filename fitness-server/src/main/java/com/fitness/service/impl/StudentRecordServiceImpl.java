package com.fitness.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fitness.common.BusinessException;
import com.fitness.common.PageResult;
import com.fitness.common.ResultCode;
import com.fitness.entity.FitnessRecord;
import com.fitness.entity.Student;
import com.fitness.mapper.FitnessRecordMapper;
import com.fitness.mapper.StudentMapper;
import com.fitness.service.StudentRecordService;
import com.fitness.vo.FitnessRecordVO;
import com.fitness.vo.TrendVO;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 学生端成绩查询实现：所有查询强制附带 studentId 条件，防止越权读取他人成绩。
 */
@Service
public class StudentRecordServiceImpl implements StudentRecordService {

    private final FitnessRecordMapper recordMapper;
    private final StudentMapper studentMapper;

    public StudentRecordServiceImpl(FitnessRecordMapper recordMapper, StudentMapper studentMapper) {
        this.recordMapper = recordMapper;
        this.studentMapper = studentMapper;
    }

    @Override
    public PageResult<FitnessRecordVO> pageRecords(Long studentId, String schoolYear, Integer semester,
                                                   long pageNum, long pageSize) {
        Page<FitnessRecord> page = recordMapper.selectPage(new Page<>(pageNum, pageSize),
                new LambdaQueryWrapper<FitnessRecord>()
                        .eq(FitnessRecord::getStudentId, studentId)
                        .eq(schoolYear != null && !schoolYear.isBlank(), FitnessRecord::getSchoolYear, schoolYear)
                        .eq(semester != null, FitnessRecord::getSemester, semester)
                        .orderByDesc(FitnessRecord::getSchoolYear)
                        .orderByDesc(FitnessRecord::getSemester)
                        .orderByDesc(FitnessRecord::getId));

        Student student = studentMapper.selectById(studentId);
        List<FitnessRecordVO> list = page.getRecords().stream().map(record -> {
            FitnessRecordVO vo = new FitnessRecordVO();
            BeanUtils.copyProperties(record, vo);
            if (student != null) {
                vo.setName(student.getName());
            }
            return vo;
        }).toList();
        return PageResult.of(list, page.getTotal(), page.getCurrent(), page.getSize());
    }

    @Override
    public FitnessRecordVO detail(Long studentId, Long recordId) {
        FitnessRecord record = recordMapper.selectById(recordId);
        if (record == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "成绩记录不存在");
        }
        if (!record.getStudentId().equals(studentId)) {
            throw new BusinessException(ResultCode.FORBIDDEN, "无权查看他人成绩");
        }
        FitnessRecordVO vo = new FitnessRecordVO();
        BeanUtils.copyProperties(record, vo);
        Student student = studentMapper.selectById(studentId);
        if (student != null) {
            vo.setName(student.getName());
        }
        return vo;
    }

    @Override
    public List<TrendVO> trend(Long studentId) {
        List<FitnessRecord> records = recordMapper.selectList(new LambdaQueryWrapper<FitnessRecord>()
                .eq(FitnessRecord::getStudentId, studentId)
                .orderByAsc(FitnessRecord::getSchoolYear)
                .orderByAsc(FitnessRecord::getSemester)
                .orderByAsc(FitnessRecord::getId));
        return records.stream()
                .map(r -> new TrendVO(r.getId(), r.getSchoolYear(), r.getSemester(),
                        r.getTestDate(), r.getTotalScore(), r.getGradeLevel()))
                .toList();
    }
}
