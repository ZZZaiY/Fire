package com.fitness.vo;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * 体质分析结果（接口 #10）
 */
@Schema(description = "体质分析")
public class AnalysisVO {

    private Long recordId;
    private String studentNo;
    private String schoolYear;
    private Integer semester;
    private BigDecimal totalScore;
    private String gradeLevel;

    /** 全部 7 项（含缺测项） */
    private List<AnalysisItemVO> items = new ArrayList<>();
    /** 薄弱项（<60），按 (60-score) 降序 */
    private List<AnalysisItemVO> weakItems = new ArrayList<>();
    /** 待提升项（60~70） */
    private List<AnalysisItemVO> improveItems = new ArrayList<>();
    /** 文字建议 */
    private List<String> suggestions = new ArrayList<>();
    /** 总体结论 */
    private String summary;

    public Long getRecordId() {
        return recordId;
    }

    public void setRecordId(Long recordId) {
        this.recordId = recordId;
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

    public List<AnalysisItemVO> getItems() {
        return items;
    }

    public void setItems(List<AnalysisItemVO> items) {
        this.items = items;
    }

    public List<AnalysisItemVO> getWeakItems() {
        return weakItems;
    }

    public void setWeakItems(List<AnalysisItemVO> weakItems) {
        this.weakItems = weakItems;
    }

    public List<AnalysisItemVO> getImproveItems() {
        return improveItems;
    }

    public void setImproveItems(List<AnalysisItemVO> improveItems) {
        this.improveItems = improveItems;
    }

    public List<String> getSuggestions() {
        return suggestions;
    }

    public void setSuggestions(List<String> suggestions) {
        this.suggestions = suggestions;
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }
}
