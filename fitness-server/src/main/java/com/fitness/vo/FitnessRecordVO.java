package com.fitness.vo;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Schema(description = "体测成绩")
public class FitnessRecordVO {

    private Long id;
    private Long studentId;
    private String studentNo;
    @Schema(description = "学生姓名")
    private String name;
    private String schoolYear;
    private Integer semester;
    private LocalDate testDate;
    @Schema(description = "年级快照")
    private String grade;
    @Schema(description = "班级快照")
    private String className;
    @Schema(description = "学院快照")
    private String college;
    private Integer gender;
    private BigDecimal height;
    private BigDecimal weight;
    private BigDecimal bmi;
    private Integer bmiScore;
    private Integer vitalCapacity;
    private Integer vitalScore;
    private BigDecimal run50m;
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
    private BigDecimal totalScore;
    private String gradeLevel;
    private LocalDateTime createTime;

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

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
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

    public Integer getBmiScore() {
        return bmiScore;
    }

    public void setBmiScore(Integer bmiScore) {
        this.bmiScore = bmiScore;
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

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }
}
