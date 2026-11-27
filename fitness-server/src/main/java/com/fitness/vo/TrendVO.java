package com.fitness.vo;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDate;

@Schema(description = "成绩趋势点")
public class TrendVO {

    private Long id;
    private String schoolYear;
    private Integer semester;
    private LocalDate testDate;
    private BigDecimal totalScore;
    private String gradeLevel;

    public TrendVO() {
    }

    public TrendVO(Long id, String schoolYear, Integer semester, LocalDate testDate,
                   BigDecimal totalScore, String gradeLevel) {
        this.id = id;
        this.schoolYear = schoolYear;
        this.semester = semester;
        this.testDate = testDate;
        this.totalScore = totalScore;
        this.gradeLevel = gradeLevel;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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
}
