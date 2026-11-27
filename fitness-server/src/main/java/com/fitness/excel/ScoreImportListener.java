package com.fitness.excel;

import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fitness.common.BusinessException;
import com.fitness.dto.ScoreExcelRow;
import com.fitness.dto.ScoreRawDTO;
import com.fitness.entity.FitnessRecord;
import com.fitness.entity.Student;
import com.fitness.mapper.FitnessRecordMapper;
import com.fitness.mapper.StudentMapper;
import com.fitness.service.ScoreCalculator;
import com.fitness.service.ScoreResult;
import com.fitness.util.TimeFormatUtil;
import com.fitness.vo.ImportErrorVO;
import com.fitness.vo.ImportResultVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * 成绩导入监听器。
 * 硬约束：单行校验失败只记录错误并继续解析，绝不因一行异常中断整个文件。
 * 错误行结构遵循执行书 6.7：row / studentNo / field（数据库字段名）/ msg。
 */
public class ScoreImportListener extends AnalysisEventListener<ScoreExcelRow> {

    private static final Logger log = LoggerFactory.getLogger(ScoreImportListener.class);
    private static final Pattern YEAR_PATTERN = Pattern.compile("^\\d{4}-\\d{4}$");

    /** 评分项 -> 中文名（仅用于提示文案） */
    private static final Map<String, String> ITEM_NAMES = Map.of(
            "bmi", "BMI（身高/体重）",
            "vitalCapacity", "肺活量",
            "run50m", "50米跑",
            "standingJump", "立定跳远",
            "sitReach", "坐位体前屈",
            "strength", "力量",
            "enduranceRun", "耐力跑"
    );

    private final StudentMapper studentMapper;
    private final FitnessRecordMapper recordMapper;
    private final ScoreCalculator scoreCalculator;
    private final Long recorderId;

    private final ImportResultVO result = new ImportResultVO();
    private final List<FitnessRecord> records = new ArrayList<>();
    private final Set<String> fileKeys = new HashSet<>();

    public ScoreImportListener(StudentMapper studentMapper, FitnessRecordMapper recordMapper,
                               ScoreCalculator scoreCalculator, Long recorderId) {
        this.studentMapper = studentMapper;
        this.recordMapper = recordMapper;
        this.scoreCalculator = scoreCalculator;
        this.recorderId = recorderId;
    }

    @Override
    public void invoke(ScoreExcelRow row, AnalysisContext context) {
        if (isBlankRow(row)) {
            return;
        }
        result.setTotal(result.getTotal() + 1);
        int rowNum = context.readRowHolder().getRowIndex() + 1;
        try {
            processRow(rowNum, row);
        } catch (Exception e) {
            // 兜底：任何未预期异常都只影响当前行
            log.warn("成绩导入第 {} 行解析异常: {}", rowNum, e.getMessage());
            result.getErrors().add(new ImportErrorVO(rowNum, nullIfBlank(row.getStudentNo()),
                    "unknown", "解析失败：" + e.getMessage()));
        }
    }

    @Override
    public void doAfterAllAnalysed(AnalysisContext context) {
        // 全部行解析完成；错误已逐行收集，由 Service 决定是否入库
        result.setFailed(result.getErrors().size());
    }

    private void processRow(int rowNum, ScoreExcelRow row) {
        List<ImportErrorVO> rowErrors = new ArrayList<>();
        String studentNo = trim(row.getStudentNo());
        String errStudentNo = studentNo.isEmpty() ? null : studentNo;
        if (studentNo.isEmpty()) {
            rowErrors.add(new ImportErrorVO(rowNum, null, "student_no", "学号不能为空"));
            result.getErrors().addAll(rowErrors);
            return;
        }

        Student student = studentMapper.selectOne(new LambdaQueryWrapper<Student>()
                .eq(Student::getStudentNo, studentNo));
        if (student == null) {
            rowErrors.add(new ImportErrorVO(rowNum, errStudentNo, "student_no", "学号不存在"));
        } else {
            if (student.getStatus() == null || student.getStatus() != 1) {
                rowErrors.add(new ImportErrorVO(rowNum, errStudentNo, "student_no", "该学生已停用"));
            }
            String name = trim(row.getName());
            if (!name.isEmpty() && !name.equals(student.getName())) {
                rowErrors.add(new ImportErrorVO(rowNum, errStudentNo, "name", "学号与姓名不匹配"));
            }
        }

        // 学年 / 学期
        String schoolYear = trim(row.getSchoolYear());
        if (!YEAR_PATTERN.matcher(schoolYear).matches()) {
            rowErrors.add(new ImportErrorVO(rowNum, errStudentNo, "school_year", "学年格式应为 yyyy-yyyy"));
        }
        Integer semester = parseSemester(trim(row.getSemester()));
        if (semester == null) {
            rowErrors.add(new ImportErrorVO(rowNum, errStudentNo, "semester", "学期只能为 1 或 2"));
        }

        // 测试日期：空值默认今天
        LocalDate testDate = LocalDate.now();
        String dateText = trim(row.getTestDate());
        if (!dateText.isEmpty()) {
            try {
                testDate = LocalDate.parse(dateText.length() >= 10 ? dateText.substring(0, 10) : dateText);
            } catch (Exception e) {
                rowErrors.add(new ImportErrorVO(rowNum, errStudentNo, "test_date", "日期格式应为 yyyy-MM-dd"));
            }
        }

        // 文件内 / 数据库重复校验
        if (student != null && semester != null && YEAR_PATTERN.matcher(schoolYear).matches()) {
            String key = studentNo + "|" + schoolYear + "|" + semester;
            if (!fileKeys.add(key)) {
                rowErrors.add(new ImportErrorVO(rowNum, errStudentNo, "school_year",
                        "文件内存在重复的学号+学年+学期"));
            } else {
                Long count = recordMapper.selectCount(new LambdaQueryWrapper<FitnessRecord>()
                        .eq(FitnessRecord::getStudentId, student.getId())
                        .eq(FitnessRecord::getSchoolYear, schoolYear)
                        .eq(FitnessRecord::getSemester, semester));
                if (count != null && count > 0) {
                    rowErrors.add(new ImportErrorVO(rowNum, errStudentNo, "school_year",
                            "该生该学年学期成绩已存在"));
                }
            }
        }

        // 原始测量值
        ScoreRawDTO raw = new ScoreRawDTO();
        BigDecimal height = parseDecimal(trim(row.getHeight()), "height", "身高", 100, 250, rowNum, errStudentNo, rowErrors);
        BigDecimal weight = parseDecimal(trim(row.getWeight()), "weight", "体重", 25, 200, rowNum, errStudentNo, rowErrors);
        Integer vital = parseInteger(trim(row.getVitalCapacity()), "vital_capacity", "肺活量", 500, 9999, rowNum, errStudentNo, rowErrors);
        BigDecimal run50 = parseDecimal(trim(row.getRun50m()), "run_50m", "50米跑", 5, 20, rowNum, errStudentNo, rowErrors);
        Integer jump = parseInteger(trim(row.getStandingJump()), "standing_jump", "立定跳远", 30, 400, rowNum, errStudentNo, rowErrors);
        BigDecimal sitReach = parseDecimal(trim(row.getSitReach()), "sit_reach", "坐位体前屈", -30, 40, rowNum, errStudentNo, rowErrors);
        Integer strength = parseInteger(trim(row.getStrengthValue()), "strength_value", "力量", 0, 100, rowNum, errStudentNo, rowErrors);
        String endurance = trim(row.getEnduranceRun());
        Integer enduranceSeconds = null;
        if (!endurance.isEmpty()) {
            try {
                enduranceSeconds = TimeFormatUtil.parseToSeconds(endurance);
                if (enduranceSeconds < 120 || enduranceSeconds > 1800) {
                    rowErrors.add(new ImportErrorVO(rowNum, errStudentNo, "endurance_run",
                            "耐力跑成绩应在 2:00~30:00 之间"));
                }
            } catch (BusinessException e) {
                rowErrors.add(new ImportErrorVO(rowNum, errStudentNo, "endurance_run",
                        "格式应为 mm:ss，且分钟≤30、秒≤59"));
            }
        }

        if (!rowErrors.isEmpty()) {
            result.getErrors().addAll(rowErrors);
            return;
        }

        raw.setHeight(height);
        raw.setWeight(weight);
        raw.setVitalCapacity(vital);
        raw.setRun50m(run50);
        raw.setStandingJump(jump);
        raw.setSitReach(sitReach);
        raw.setStrengthValue(strength);
        raw.setEnduranceRun(endurance.isEmpty() ? null : endurance);

        ScoreResult score;
        try {
            score = scoreCalculator.calculate(student.getGender(), student.getGrade(), raw);
        } catch (Exception e) {
            result.getErrors().add(new ImportErrorVO(rowNum, errStudentNo, "unknown",
                    "评分失败：" + e.getMessage()));
            return;
        }

        // 空值项跳过计分并提示（执行书 6.7 第 5 条）
        for (String item : score.getMissingItems()) {
            result.getWarnings().add("第 " + rowNum + " 行：" + ITEM_NAMES.getOrDefault(item, item)
                    + " 为空，已跳过该项计分");
        }

        FitnessRecord record = new FitnessRecord();
        record.setStudentId(student.getId());
        record.setStudentNo(student.getStudentNo());
        record.setSchoolYear(schoolYear);
        record.setSemester(semester);
        record.setTestDate(testDate);
        // 快照字段：录入时写入
        record.setGrade(student.getGrade());
        record.setClassName(student.getClassName());
        record.setCollege(student.getCollege());
        record.setGender(student.getGender());
        record.setHeight(height);
        record.setWeight(weight);
        record.setBmi(score.getBmi());
        record.setVitalCapacity(vital);
        record.setVitalScore(score.getVitalScore());
        record.setRun50m(run50);
        record.setRun50Score(score.getRun50Score());
        record.setStandingJump(jump);
        record.setJumpScore(score.getJumpScore());
        record.setSitReach(sitReach);
        record.setSitReachScore(score.getSitReachScore());
        record.setStrengthValue(strength);
        record.setStrengthScore(score.getStrengthScore());
        record.setEnduranceRun(endurance.isEmpty() ? null : endurance);
        record.setEnduranceSeconds(score.getEnduranceSeconds());
        record.setEnduranceScore(score.getEnduranceScore());
        record.setBmiScore(score.getBmiScore());
        record.setTotalScore(score.getTotalScore());
        record.setGradeLevel(score.getGradeLevel());
        record.setRecorderId(recorderId);
        records.add(record);
    }

    private BigDecimal parseDecimal(String text, String fieldCode, String label, double min, double max,
                                    int rowNum, String studentNo, List<ImportErrorVO> errors) {
        if (text.isEmpty()) {
            return null;
        }
        try {
            BigDecimal value = new BigDecimal(text);
            if (value.doubleValue() < min || value.doubleValue() > max) {
                errors.add(new ImportErrorVO(rowNum, studentNo, fieldCode,
                        label + "应在 " + trimNumber(min) + "~" + trimNumber(max) + " 之间"));
                return null;
            }
            return value;
        } catch (NumberFormatException e) {
            errors.add(new ImportErrorVO(rowNum, studentNo, fieldCode, label + "必须是数字"));
            return null;
        }
    }

    private Integer parseInteger(String text, String fieldCode, String label, int min, int max,
                                 int rowNum, String studentNo, List<ImportErrorVO> errors) {
        if (text.isEmpty()) {
            return null;
        }
        try {
            BigDecimal value = new BigDecimal(text);
            if (value.stripTrailingZeros().scale() > 0) {
                errors.add(new ImportErrorVO(rowNum, studentNo, fieldCode, label + "必须是整数"));
                return null;
            }
            int result = value.intValue();
            if (result < min || result > max) {
                errors.add(new ImportErrorVO(rowNum, studentNo, fieldCode,
                        label + "应在 " + min + "~" + max + " 之间"));
                return null;
            }
            return result;
        } catch (Exception e) {
            errors.add(new ImportErrorVO(rowNum, studentNo, fieldCode, label + "必须是整数"));
            return null;
        }
    }

    private Integer parseSemester(String text) {
        if ("1".equals(text)) {
            return 1;
        }
        if ("2".equals(text)) {
            return 2;
        }
        return null;
    }

    private String trimNumber(double value) {
        return value == Math.floor(value) ? String.valueOf((int) value) : String.valueOf(value);
    }

    private boolean isBlankRow(ScoreExcelRow row) {
        return trim(row.getStudentNo()).isEmpty()
                && trim(row.getName()).isEmpty()
                && trim(row.getSchoolYear()).isEmpty()
                && trim(row.getSemester()).isEmpty()
                && trim(row.getTestDate()).isEmpty()
                && trim(row.getHeight()).isEmpty()
                && trim(row.getWeight()).isEmpty()
                && trim(row.getVitalCapacity()).isEmpty()
                && trim(row.getRun50m()).isEmpty()
                && trim(row.getStandingJump()).isEmpty()
                && trim(row.getSitReach()).isEmpty()
                && trim(row.getStrengthValue()).isEmpty()
                && trim(row.getEnduranceRun()).isEmpty();
    }

    private String nullIfBlank(String value) {
        String trim = trim(value);
        return trim.isEmpty() ? null : trim;
    }

    private String trim(String value) {
        return value == null ? "" : value.trim();
    }

    public ImportResultVO getResult() {
        return result;
    }

    public List<FitnessRecord> getRecords() {
        return records;
    }
}
