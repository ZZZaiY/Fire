package com.fitness.service.impl;

import com.alibaba.excel.EasyExcel;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fitness.common.BusinessException;
import com.fitness.common.PageResult;
import com.fitness.common.ResultCode;
import com.fitness.dto.ScoreExcelRow;
import com.fitness.dto.ScoreQueryDTO;
import com.fitness.dto.ScoreRawDTO;
import com.fitness.dto.ScoreSaveDTO;
import com.fitness.entity.FitnessRecord;
import com.fitness.entity.Student;
import com.fitness.excel.ScoreImportListener;
import com.fitness.mapper.FitnessRecordMapper;
import com.fitness.mapper.StudentMapper;
import com.fitness.service.ScoreCalculator;
import com.fitness.service.ScoreManageService;
import com.fitness.service.ScoreResult;
import com.fitness.util.RedisKeyUtil;
import com.fitness.util.UserContext;
import com.fitness.vo.FitnessRecordVO;
import com.fitness.vo.ImportResultVO;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.data.redis.core.Cursor;
import org.springframework.data.redis.core.ScanOptions;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 教师端成绩管理实现。
 * 录入/修改一律由服务端重新计算单项得分与总分，前端传入的分数不被信任。
 */
@Service
public class ScoreManageServiceImpl implements ScoreManageService {

    private static final Logger log = LoggerFactory.getLogger(ScoreManageServiceImpl.class);

    private static final List<List<String>> SCORE_HEAD = List.of(
            List.of("学号"), List.of("姓名"), List.of("学年"), List.of("学期"), List.of("测试日期"),
            List.of("身高(cm)"), List.of("体重(kg)"), List.of("肺活量(ml)"), List.of("50米跑(秒)"),
            List.of("立定跳远(cm)"), List.of("坐位体前屈(cm)"), List.of("力量(次)"), List.of("耐力跑(mm:ss)"),
            List.of("BMI"), List.of("BMI得分"), List.of("肺活量得分"), List.of("50米得分"),
            List.of("跳远得分"), List.of("体前屈得分"), List.of("力量得分"), List.of("耐力得分"),
            List.of("总分"), List.of("等级")
    );

    private final FitnessRecordMapper recordMapper;
    private final StudentMapper studentMapper;
    private final ScoreCalculator scoreCalculator;
    private final StringRedisTemplate redisTemplate;

    public ScoreManageServiceImpl(FitnessRecordMapper recordMapper, StudentMapper studentMapper,
                                  ScoreCalculator scoreCalculator, StringRedisTemplate redisTemplate) {
        this.recordMapper = recordMapper;
        this.studentMapper = studentMapper;
        this.scoreCalculator = scoreCalculator;
        this.redisTemplate = redisTemplate;
    }

    @Override
    public PageResult<FitnessRecordVO> pageScores(ScoreQueryDTO query) {
        LambdaQueryWrapper<FitnessRecord> wrapper = buildWrapper(query);
        Page<FitnessRecord> page = recordMapper.selectPage(
                new Page<>(query.getPageNum(), query.getPageSize()), wrapper);
        List<FitnessRecordVO> list = toVOList(page.getRecords());
        return PageResult.of(list, page.getTotal(), page.getCurrent(), page.getSize());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public FitnessRecordVO save(ScoreSaveDTO dto) {
        Student student = resolveStudent(dto, null);
        if (student.getStatus() == null || student.getStatus() != 1) {
            throw new BusinessException(ResultCode.FORBIDDEN, "该学生已停用");
        }
        Long exists = recordMapper.selectCount(new LambdaQueryWrapper<FitnessRecord>()
                .eq(FitnessRecord::getStudentId, student.getId())
                .eq(FitnessRecord::getSchoolYear, dto.getSchoolYear())
                .eq(FitnessRecord::getSemester, dto.getSemester()));
        if (exists != null && exists > 0) {
            throw new BusinessException("该学生该学年学期成绩已存在，请使用修改");
        }

        FitnessRecord record = assemble(student, dto.getSchoolYear(), dto.getSemester(),
                dto.getTestDate(), dto, UserContext.getUserId());
        recordMapper.insert(record);
        evictStatCache();
        return toVO(record, student.getName());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public FitnessRecordVO update(Long id, ScoreSaveDTO dto) {
        FitnessRecord record = recordMapper.selectById(id);
        if (record == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "成绩记录不存在");
        }
        // 学年/学期若变更，需检查唯一性
        boolean periodChanged = !record.getSchoolYear().equals(dto.getSchoolYear())
                || !record.getSemester().equals(dto.getSemester());
        if (periodChanged) {
            Long exists = recordMapper.selectCount(new LambdaQueryWrapper<FitnessRecord>()
                    .eq(FitnessRecord::getStudentId, record.getStudentId())
                    .eq(FitnessRecord::getSchoolYear, dto.getSchoolYear())
                    .eq(FitnessRecord::getSemester, dto.getSemester())
                    .ne(FitnessRecord::getId, id));
            if (exists != null && exists > 0) {
                throw new BusinessException("目标学年学期成绩已存在");
            }
        }

        Student student = resolveStudent(dto, record);
        // 快照字段（grade/class_name/college）保持不变，仅更新原始值与重算分数
        FitnessRecord updated = new FitnessRecord();
        updated.setId(id);
        updated.setStudentId(record.getStudentId());
        updated.setStudentNo(record.getStudentNo());
        updated.setSchoolYear(dto.getSchoolYear());
        updated.setSemester(dto.getSemester());
        updated.setTestDate(dto.getTestDate() == null ? record.getTestDate() : dto.getTestDate());
        updated.setGrade(record.getGrade());
        updated.setClassName(record.getClassName());
        updated.setCollege(record.getCollege());
        updated.setGender(record.getGender() == null ? student.getGender() : record.getGender());
        updated.setRecorderId(record.getRecorderId());
        updated.setCreateTime(record.getCreateTime());

        applyRaw(updated, dto);
        ScoreResult result = scoreCalculator.calculate(updated.getGender(), updated.getGrade(), dto);
        applyScore(updated, result);
        if (updated.getTotalScore() == null) {
            throw new BusinessException("评分表无法匹配当前输入，请检查数据");
        }

        recordMapper.updateById(updated);
        redisTemplate.delete(RedisKeyUtil.analysis(id));
        evictStatCache();
        return toVO(updated, student.getName());
    }

    /**
     * 解析成绩所属学生：studentId / studentNo 二选一，二者都传时必须一致。
     * 修改成绩时不允许更换所属学生。
     */
    private Student resolveStudent(ScoreSaveDTO dto, FitnessRecord record) {
        String studentNo = dto.getStudentNo() == null ? "" : dto.getStudentNo().trim();
        Long studentId = dto.getStudentId();
        if (studentNo.isEmpty() && studentId == null) {
            if (record != null) {
                Student existing = studentMapper.selectById(record.getStudentId());
                if (existing == null) {
                    throw new BusinessException(ResultCode.NOT_FOUND, "学生不存在");
                }
                return existing;
            }
            throw new BusinessException("学号和学生ID不能同时为空");
        }

        Student byNo = studentNo.isEmpty() ? null : studentMapper.selectOne(
                new LambdaQueryWrapper<Student>().eq(Student::getStudentNo, studentNo));
        Student byId = studentId == null ? null : studentMapper.selectById(studentId);

        if (byNo != null && byId != null && !byNo.getId().equals(byId.getId())) {
            throw new BusinessException("学号与学生ID不匹配");
        }
        Student student = byNo != null ? byNo : byId;
        if (student == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, studentNo.isEmpty() ? "学生不存在" : "学号不存在");
        }
        if (record != null && !student.getId().equals(record.getStudentId())) {
            throw new BusinessException("不允许修改成绩所属学生");
        }
        return student;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        FitnessRecord record = recordMapper.selectById(id);
        if (record == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "成绩记录不存在");
        }
        recordMapper.deleteById(id);
        redisTemplate.delete(RedisKeyUtil.analysis(id));
        evictStatCache();
    }

    @Override
    public void downloadTemplate(HttpServletResponse response) {
        List<List<String>> head = SCORE_HEAD.subList(0, 13);
        List<List<Object>> sample = List.of(List.of(
                "2023001", "学生01", "2025-2026", "1", "2025-11-15",
                "174", "66", "4800", "7.2", "258", "18.5", "15", "3:45"
        ));
        writeExcel(response, head, sample, "成绩导入模板.xlsx");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ImportResultVO importScores(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("请选择要导入的 Excel 文件");
        }
        ScoreImportListener listener = new ScoreImportListener(studentMapper, recordMapper,
                scoreCalculator, UserContext.getUserId());
        try (InputStream in = file.getInputStream()) {
            EasyExcel.read(in, ScoreExcelRow.class, listener).sheet().doRead();
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("成绩导入失败: {}", e.getMessage(), e);
            throw new BusinessException("Excel 解析失败，请使用系统模板");
        }

        ImportResultVO result = listener.getResult();
        result.setFailed(result.getErrors().size());
        if (!result.getErrors().isEmpty()) {
            // 存在错误行：整批不入库，返回全部错误明细（执行书 6.7）
            result.setSuccess(0);
            return result;
        }
        for (FitnessRecord record : listener.getRecords()) {
            recordMapper.insert(record);
        }
        result.setSuccess(listener.getRecords().size());
        if (result.getSuccess() > 0) {
            evictStatCache();
        }
        return result;
    }

    @Override
    public void exportScores(ScoreQueryDTO query, HttpServletResponse response) {
        List<FitnessRecord> records = recordMapper.selectList(buildWrapper(query));
        Map<Long, Student> studentMap = records.isEmpty() ? Map.of()
                : studentMapper.selectBatchIds(records.stream().map(FitnessRecord::getStudentId).distinct().toList())
                .stream().collect(Collectors.toMap(Student::getId, Function.identity()));
        List<List<Object>> rows = new ArrayList<>();
        for (FitnessRecord r : records) {
            Student s = studentMap.get(r.getStudentId());
            rows.add(java.util.Arrays.asList(
                    r.getStudentNo(), s == null ? "" : s.getName(), r.getSchoolYear(), r.getSemester(),
                    r.getTestDate() == null ? "" : r.getTestDate().toString(),
                    r.getHeight(), r.getWeight(), r.getVitalCapacity(), r.getRun50m(),
                    r.getStandingJump(), r.getSitReach(), r.getStrengthValue(), r.getEnduranceRun(),
                    r.getBmi(), r.getBmiScore(), r.getVitalScore(), r.getRun50Score(),
                    r.getJumpScore(), r.getSitReachScore(), r.getStrengthScore(), r.getEnduranceScore(),
                    r.getTotalScore(), r.getGradeLevel()
            ));
        }
        writeExcel(response, SCORE_HEAD, rows, "体测成绩.xlsx");
    }

    /**
     * 构建成绩记录并重算分数（成绩录入，#23）
     */
    private FitnessRecord assemble(Student student, String schoolYear, Integer semester, LocalDate testDate,
                                   ScoreRawDTO raw, Long recorderId) {
        FitnessRecord record = new FitnessRecord();
        record.setStudentId(student.getId());
        record.setStudentNo(student.getStudentNo());
        record.setSchoolYear(schoolYear);
        record.setSemester(semester);
        record.setTestDate(testDate == null ? LocalDate.now() : testDate);
        // 快照字段：仅录入时写入
        record.setGrade(student.getGrade());
        record.setClassName(student.getClassName());
        record.setCollege(student.getCollege());
        record.setGender(student.getGender());
        record.setRecorderId(recorderId);

        applyRaw(record, raw);
        ScoreResult result = scoreCalculator.calculate(record.getGender(), record.getGrade(), raw);
        applyScore(record, result);
        if (record.getTotalScore() == null) {
            throw new BusinessException("评分表无法匹配当前输入，请检查数据");
        }
        return record;
    }

    /**
     * 原始测量值写入实体
     */
    private void applyRaw(FitnessRecord record, ScoreRawDTO raw) {
        record.setHeight(raw.getHeight());
        record.setWeight(raw.getWeight());
        record.setVitalCapacity(raw.getVitalCapacity());
        record.setRun50m(raw.getRun50m());
        record.setStandingJump(raw.getStandingJump());
        record.setSitReach(raw.getSitReach());
        record.setStrengthValue(raw.getStrengthValue());
        record.setEnduranceRun(raw.getEnduranceRun());
    }

    private void applyScore(FitnessRecord record, ScoreResult result) {
        record.setBmi(result.getBmi());
        record.setBmiScore(result.getBmiScore());
        record.setVitalScore(result.getVitalScore());
        record.setRun50Score(result.getRun50Score());
        record.setJumpScore(result.getJumpScore());
        record.setSitReachScore(result.getSitReachScore());
        record.setStrengthScore(result.getStrengthScore());
        record.setEnduranceScore(result.getEnduranceScore());
        record.setEnduranceSeconds(result.getEnduranceSeconds());
        record.setTotalScore(result.getTotalScore());
        record.setGradeLevel(result.getGradeLevel());
    }

    private LambdaQueryWrapper<FitnessRecord> buildWrapper(ScoreQueryDTO query) {
        LambdaQueryWrapper<FitnessRecord> wrapper = new LambdaQueryWrapper<FitnessRecord>()
                .eq(notBlank(query.getSchoolYear()), FitnessRecord::getSchoolYear, query.getSchoolYear())
                .eq(query.getSemester() != null, FitnessRecord::getSemester, query.getSemester())
                .eq(notBlank(query.getClassName()), FitnessRecord::getClassName, query.getClassName())
                .eq(notBlank(query.getGrade()), FitnessRecord::getGrade, query.getGrade())
                .eq(notBlank(query.getGradeLevel()), FitnessRecord::getGradeLevel, query.getGradeLevel())
                .like(notBlank(query.getStudentNo()), FitnessRecord::getStudentNo, query.getStudentNo());

        if (notBlank(query.getKeyword())) {
            List<Long> ids = studentMapper.selectList(new LambdaQueryWrapper<Student>()
                            .like(Student::getName, query.getKeyword())
                            .or()
                            .like(Student::getStudentNo, query.getKeyword()))
                    .stream().map(Student::getId).toList();
            if (ids.isEmpty()) {
                wrapper.eq(FitnessRecord::getId, -1L);
            } else {
                wrapper.in(FitnessRecord::getStudentId, ids);
            }
        }
        wrapper.orderByDesc(FitnessRecord::getSchoolYear)
                .orderByDesc(FitnessRecord::getSemester)
                .orderByDesc(FitnessRecord::getId);
        return wrapper;
    }

    private List<FitnessRecordVO> toVOList(List<FitnessRecord> records) {
        if (records.isEmpty()) {
            return List.of();
        }
        Map<Long, Student> studentMap = studentMapper.selectBatchIds(
                        records.stream().map(FitnessRecord::getStudentId).distinct().toList())
                .stream().collect(Collectors.toMap(Student::getId, Function.identity()));
        return records.stream().map(r -> {
            Student s = studentMap.get(r.getStudentId());
            return toVO(r, s == null ? null : s.getName());
        }).toList();
    }

    private FitnessRecordVO toVO(FitnessRecord record, String name) {
        FitnessRecordVO vo = new FitnessRecordVO();
        BeanUtils.copyProperties(record, vo);
        vo.setName(name);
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
                    .sheet("体测成绩")
                    .doWrite(rows);
        } catch (Exception e) {
            log.error("Excel 导出失败: {}", e.getMessage(), e);
            throw new BusinessException("Excel 导出失败");
        }
    }

    /**
     * 成绩变更后清理统计缓存（SCAN，禁止 KEYS）
     */
    private void evictStatCache() {
        try (Cursor<String> cursor = redisTemplate.scan(ScanOptions.scanOptions()
                .match(RedisKeyUtil.STAT_PATTERN).count(200).build())) {
            List<String> keys = new ArrayList<>();
            cursor.forEachRemaining(keys::add);
            if (!keys.isEmpty()) {
                redisTemplate.delete(keys);
            }
        } catch (Exception e) {
            log.warn("清理统计缓存失败：{}", e.getMessage());
        }
    }

    private boolean notBlank(String value) {
        return value != null && !value.isBlank();
    }
}
