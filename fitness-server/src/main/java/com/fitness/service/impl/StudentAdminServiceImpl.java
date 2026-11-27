package com.fitness.service.impl;

import com.alibaba.excel.EasyExcel;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fitness.common.BusinessException;
import com.fitness.common.PageResult;
import com.fitness.common.ResultCode;
import com.fitness.dto.StudentDTO;
import com.fitness.dto.StudentExcelRow;
import com.fitness.dto.StudentQueryDTO;
import com.fitness.entity.ClockRecord;
import com.fitness.entity.FitnessRecord;
import com.fitness.entity.Student;
import com.fitness.excel.StudentImportListener;
import com.fitness.mapper.ClockRecordMapper;
import com.fitness.mapper.FitnessRecordMapper;
import com.fitness.mapper.StudentMapper;
import com.fitness.service.StudentAdminService;
import com.fitness.vo.ImportErrorVO;
import com.fitness.vo.ImportResultVO;
import com.fitness.vo.StudentVO;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * 教师端学生管理实现。
 * 注意：修改学生信息只更新 t_student，不回溯更新成绩表中的 grade/class_name/college 快照。
 */
@Service
public class StudentAdminServiceImpl implements StudentAdminService {

    private static final Logger log = LoggerFactory.getLogger(StudentAdminServiceImpl.class);
    private static final Pattern STUDENT_NO_PATTERN = Pattern.compile("^[A-Za-z0-9]{4,20}$");
    private static final Set<String> GRADES = Set.of("大一", "大二", "大三", "大四");

    private final StudentMapper studentMapper;
    private final FitnessRecordMapper recordMapper;
    private final ClockRecordMapper clockRecordMapper;

    public StudentAdminServiceImpl(StudentMapper studentMapper, FitnessRecordMapper recordMapper,
                                   ClockRecordMapper clockRecordMapper) {
        this.studentMapper = studentMapper;
        this.recordMapper = recordMapper;
        this.clockRecordMapper = clockRecordMapper;
    }

    @Override
    public PageResult<StudentVO> page(StudentQueryDTO query) {
        String keyword = trim(query.getKeyword());
        Page<Student> page = studentMapper.selectPage(new Page<>(query.getPageNum(), query.getPageSize()),
                new LambdaQueryWrapper<Student>()
                        .and(!keyword.isEmpty(), w -> w.like(Student::getStudentNo, keyword)
                                .or().like(Student::getName, keyword))
                        .eq(!trim(query.getClassName()).isEmpty(), Student::getClassName,
                                trim(query.getClassName()))
                        .eq(!trim(query.getGrade()).isEmpty(), Student::getGrade, trim(query.getGrade()))
                        .orderByAsc(Student::getStudentNo));
        return PageResult.of(page.getRecords().stream().map(this::toVO).toList(),
                page.getTotal(), page.getCurrent(), page.getSize());
    }

    @Override
    public StudentVO create(StudentDTO dto) {
        String studentNo = dto.getStudentNo().trim();
        Long exists = studentMapper.selectCount(new LambdaQueryWrapper<Student>()
                .eq(Student::getStudentNo, studentNo));
        if (exists != null && exists > 0) {
            throw new BusinessException("学号已存在");
        }
        Student student = new Student();
        BeanUtils.copyProperties(dto, student);
        student.setStudentNo(studentNo);
        student.setName(dto.getName().trim());
        student.setClassName(dto.getClassName().trim());
        student.setCollege(dto.getCollege().trim());
        student.setStatus(dto.getStatus() == null ? 1 : dto.getStatus());
        student.setOpenid(null);
        studentMapper.insert(student);
        return toVO(student);
    }

    @Override
    public StudentVO update(Long id, StudentDTO dto) {
        Student student = studentMapper.selectById(id);
        if (student == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "学生不存在");
        }
        String studentNo = dto.getStudentNo().trim();
        Long exists = studentMapper.selectCount(new LambdaQueryWrapper<Student>()
                .eq(Student::getStudentNo, studentNo)
                .ne(Student::getId, id));
        if (exists != null && exists > 0) {
            throw new BusinessException("学号已被其他学生使用");
        }
        // 仅更新基础信息；成绩表快照保持不变
        student.setStudentNo(studentNo);
        student.setName(dto.getName().trim());
        student.setGender(dto.getGender());
        student.setGrade(dto.getGrade());
        student.setClassName(dto.getClassName().trim());
        student.setCollege(dto.getCollege().trim());
        if (dto.getStatus() != null) {
            student.setStatus(dto.getStatus());
        }
        studentMapper.updateById(student);
        return toVO(student);
    }

    @Override
    public void delete(Long id) {
        Student student = studentMapper.selectById(id);
        if (student == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "学生不存在");
        }
        Long recordCount = recordMapper.selectCount(new LambdaQueryWrapper<FitnessRecord>()
                .eq(FitnessRecord::getStudentId, id));
        if (recordCount != null && recordCount > 0) {
            throw new BusinessException("该学生存在体测成绩，请先删除成绩后再删除学生");
        }
        Long clockCount = clockRecordMapper.selectCount(new LambdaQueryWrapper<ClockRecord>()
                .eq(ClockRecord::getStudentId, id));
        if (clockCount != null && clockCount > 0) {
            throw new BusinessException("该学生存在打卡记录，暂不能删除");
        }
        studentMapper.deleteById(id);
    }

    @Override
    public void downloadTemplate(HttpServletResponse response) {
        List<List<String>> head = List.of(
                List.of("学号"), List.of("姓名"), List.of("性别（男/女）"),
                List.of("年级（大一~大四）"), List.of("班级"), List.of("学院"));
        List<List<Object>> sample = List.of(
                List.of("2023101", "张三", "男", "大一", "计科2401", "计算机学院"));
        writeExcel(response, head, sample, "学生导入模板.xlsx");
    }

    @Override
    public ImportResultVO importStudents(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("请选择要导入的 Excel 文件");
        }
        StudentImportListener listener = new StudentImportListener();
        try (InputStream in = file.getInputStream()) {
            EasyExcel.read(in, StudentExcelRow.class, listener).sheet().doRead();
        } catch (Exception e) {
            log.error("学生导入解析失败: {}", e.getMessage(), e);
            throw new BusinessException("Excel 解析失败，请使用系统模板");
        }

        ImportResultVO result = new ImportResultVO();
        Set<String> fileStudentNos = new HashSet<>();
        int success = 0;
        int failRows = 0;
        for (StudentImportListener.RowData rowData : listener.getRows()) {
            List<ImportErrorVO> rowErrors = validate(rowData.getRowNum(), rowData.getRow(), fileStudentNos);
            if (!rowErrors.isEmpty()) {
                result.getErrors().addAll(rowErrors);
                failRows++;
                continue;
            }
            StudentExcelRow row = rowData.getRow();
            Student student = new Student();
            student.setStudentNo(row.getStudentNo().trim());
            student.setName(row.getName().trim());
            student.setGender("男".equals(row.getGender().trim()) ? 1 : 2);
            student.setGrade(row.getGrade().trim());
            student.setClassName(row.getClassName().trim());
            student.setCollege(row.getCollege().trim());
            student.setStatus(1);
            try {
                studentMapper.insert(student);
                success++;
            } catch (DuplicateKeyException e) {
                result.getErrors().add(new ImportErrorVO(rowData.getRowNum(), row.getStudentNo().trim(),
                        "student_no", "学号已存在"));
                failRows++;
            }
        }
        result.setTotal(listener.getRows().size());
        result.setSuccess(success);
        result.setFailed(failRows);
        return result;
    }

    /** 单行校验：任何错误只记录，不中断整个文件 */
    private List<ImportErrorVO> validate(int rowNum, StudentExcelRow row, Set<String> fileStudentNos) {
        List<ImportErrorVO> errors = new ArrayList<>();
        String studentNo = trim(row.getStudentNo());
        String errStudentNo = studentNo.isEmpty() ? null : studentNo;
        String name = trim(row.getName());
        String gender = trim(row.getGender());
        String grade = trim(row.getGrade());
        String className = trim(row.getClassName());
        String college = trim(row.getCollege());

        if (studentNo.isEmpty()) {
            errors.add(new ImportErrorVO(rowNum, null, "student_no", "学号不能为空"));
        } else if (!STUDENT_NO_PATTERN.matcher(studentNo).matches()) {
            errors.add(new ImportErrorVO(rowNum, errStudentNo, "student_no", "学号只能为 4~20 位字母或数字"));
        } else if (!fileStudentNos.add(studentNo)) {
            errors.add(new ImportErrorVO(rowNum, errStudentNo, "student_no", "文件内学号重复"));
        } else {
            Long exists = studentMapper.selectCount(new LambdaQueryWrapper<Student>()
                    .eq(Student::getStudentNo, studentNo));
            if (exists != null && exists > 0) {
                errors.add(new ImportErrorVO(rowNum, errStudentNo, "student_no", "学号已存在"));
            }
        }
        if (name.isEmpty()) {
            errors.add(new ImportErrorVO(rowNum, errStudentNo, "name", "姓名不能为空"));
        } else if (name.length() < 2 || name.length() > 20) {
            errors.add(new ImportErrorVO(rowNum, errStudentNo, "name", "姓名长度应为 2~20 个字符"));
        }
        if (!"男".equals(gender) && !"女".equals(gender)) {
            errors.add(new ImportErrorVO(rowNum, errStudentNo, "gender", "性别只能为 男 或 女"));
        }
        if (!GRADES.contains(grade)) {
            errors.add(new ImportErrorVO(rowNum, errStudentNo, "grade", "年级只能为 大一/大二/大三/大四"));
        }
        if (className.isEmpty() || className.length() > 50) {
            errors.add(new ImportErrorVO(rowNum, errStudentNo, "class_name", "班级不能为空且不超过 50 字"));
        }
        if (college.isEmpty() || college.length() > 50) {
            errors.add(new ImportErrorVO(rowNum, errStudentNo, "college", "学院不能为空且不超过 50 字"));
        }
        return errors;
    }

    private StudentVO toVO(Student student) {
        StudentVO vo = new StudentVO();
        BeanUtils.copyProperties(student, vo);
        vo.setOpenidBound(student.getOpenid() != null && !student.getOpenid().isEmpty());
        return vo;
    }

    private void writeExcel(HttpServletResponse response, List<List<String>> head,
                            List<List<Object>> rows, String filename) {
        try {
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setCharacterEncoding(StandardCharsets.UTF_8.name());
            String encoded = URLEncoder.encode(filename, StandardCharsets.UTF_8).replace("+", "%20");
            response.setHeader("Content-Disposition", "attachment; filename*=UTF-8''" + encoded);
            EasyExcel.write(response.getOutputStream())
                    .head(head)
                    .sheet("学生信息")
                    .doWrite(rows);
        } catch (Exception e) {
            log.error("下载学生模板失败: {}", e.getMessage(), e);
            throw new BusinessException("下载模板失败");
        }
    }

    private String trim(String value) {
        return value == null ? "" : value.trim();
    }
}
