package com.fitness.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 体测成绩实体（t_fitness_record）。
 * 快照字段 grade / class_name / college 仅在录入时从 t_student 写入，此后不再变更。
 */
@TableName("t_fitness_record")
public class FitnessRecord {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long studentId;
    private String studentNo;
    private String schoolYear;
    private Integer semester;
    private LocalDate testDate;
    /** 快照：年级 */
    private String grade;
    /** 快照：班级 */
    private String className;
    /** 快照：学院 */
    private String college;
    private Integer gender;

    private BigDecimal height;
    private BigDecimal weight;
    private BigDecimal bmi;
    private Integer vitalCapacity;
    private Integer vitalScore;
    @TableField("run_50m")
    private BigDecimal run50m;
    @TableField("run50_score")
    private Integer run50Score;
    private Integer standingJump;
    private Integer jumpScore;
    private BigDecimal sitReach;
    private Integer sitReachScore;
    private Integer strengthValue;
    private Integer strengthScore;
    private String enduranceRun;
    private Integer enduranceSeconds;
    private Integer enduranceScore;
    private Integer bmiScore;
    private BigDecimal totalScore;
    private String gradeLevel;
    private Long recorderId;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    public String getStudentNo() {
        return studentNo;
    }

    public void setStudentNo(String studentNo) {
        this.studentNo = studentNo;
    }

    public String getSchoolYear() {
        return schoolYear;
    }

    public void setSchoolYear(String schoolYear) {
        this.schoolYear = schoolYear;
    }

    public Integer getSemester() {
        return semester;
    }

    public void setSemester(Integer semester) {
        this.semester = semester;
    }

    public LocalDate getTestDate() {
        return testDate;
    }

    public void setTestDate(LocalDate testDate) {
        this.testDate = testDate;
    }

    public String getGrade() {
        return grade;
    }

    public void setGrade(String grade) {
        this.grade = grade;
    }

    public String getClassName() {
        return className;
    }

    public void setClassName(String className) {
        this.className = className;
    }

    public String getCollege() {
        return college;
    }

    public void setCollege(String college) {
        this.college = college;
    }

    public Integer getGender() {
        return gender;
    }

    public void setGender(Integer gender) {
        this.gender = gender;
    }

    public BigDecimal getHeight() {
        return height;
    }

    public void setHeight(BigDecimal height) {
        this.height = height;
    }

    public BigDecimal getWeight() {
        return weight;
    }

    public void setWeight(BigDecimal weight) {
        this.weight = weight;
    }

    public BigDecimal getBmi() {
        return bmi;
    }

    public void setBmi(BigDecimal bmi) {
        this.bmi = bmi;
    }

    public Integer getVitalCapacity() {
        return vitalCapacity;
    }

    public void setVitalCapacity(Integer vitalCapacity) {
        this.vitalCapacity = vitalCapacity;
    }

    public Integer getVitalScore() {
        return vitalScore;
    }

    public void setVitalScore(Integer vitalScore) {
        this.vitalScore = vitalScore;
    }

    public BigDecimal getRun50m() {
        return run50m;
    }

    public void setRun50m(BigDecimal run50m) {
        this.run50m = run50m;
    }

    public Integer getRun50Score() {
        return run50Score;
    }

    public void setRun50Score(Integer run50Score) {
        this.run50Score = run50Score;
    }

    public Integer getStandingJump() {
        return standingJump;
    }

    public void setStandingJump(Integer standingJump) {
        this.standingJump = standingJump;
    }

    public Integer getJumpScore() {
        return jumpScore;
    }

    public void setJumpScore(Integer jumpScore) {
        this.jumpScore = jumpScore;
    }

    public BigDecimal getSitReach() {
        return sitReach;
    }

    public void setSitReach(BigDecimal sitReach) {
        this.sitReach = sitReach;
    }

    public Integer getSitReachScore() {
        return sitReachScore;
    }

    public void setSitReachScore(Integer sitReachScore) {
        this.sitReachScore = sitReachScore;
    }

    public Integer getStrengthValue() {
        return strengthValue;
    }

    public void setStrengthValue(Integer strengthValue) {
        this.strengthValue = strengthValue;
    }

    public Integer getStrengthScore() {
        return strengthScore;
    }

    public void setStrengthScore(Integer strengthScore) {
        this.strengthScore = strengthScore;
    }

    public String getEnduranceRun() {
        return enduranceRun;
    }

    public void setEnduranceRun(String enduranceRun) {
        this.enduranceRun = enduranceRun;
    }

    public Integer getEnduranceSeconds() {
        return enduranceSeconds;
    }

    public void setEnduranceSeconds(Integer enduranceSeconds) {
        this.enduranceSeconds = enduranceSeconds;
    }

    public Integer getEnduranceScore() {
        return enduranceScore;
    }

    public void setEnduranceScore(Integer enduranceScore) {
        this.enduranceScore = enduranceScore;
    }

    public Integer getBmiScore() {
        return bmiScore;
    }

    public void setBmiScore(Integer bmiScore) {
        this.bmiScore = bmiScore;
    }

    public BigDecimal getTotalScore() {
        return totalScore;
    }

    public void setTotalScore(BigDecimal totalScore) {
        this.totalScore = totalScore;
    }

    public String getGradeLevel() {
        return gradeLevel;
    }

    public void setGradeLevel(String gradeLevel) {
        this.gradeLevel = gradeLevel;
    }

    public Long getRecorderId() {
        return recorderId;
    }

    public void setRecorderId(Long recorderId) {
        this.recorderId = recorderId;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }

    public LocalDateTime getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(LocalDateTime updateTime) {
        this.updateTime = updateTime;
    }
}
