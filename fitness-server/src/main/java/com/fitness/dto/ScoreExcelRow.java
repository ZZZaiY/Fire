package com.fitness.dto;

import com.alibaba.excel.annotation.ExcelProperty;

/**
 * 成绩导入行（全部按字符串读取，校验在 ScoreImportListener 中完成）。
 * 列顺序与导出/模板保持一致。
 */
public class ScoreExcelRow {

    @ExcelProperty(index = 0)
    private String studentNo;
    @ExcelProperty(index = 1)
    private String name;
    @ExcelProperty(index = 2)
    private String schoolYear;
    @ExcelProperty(index = 3)
    private String semester;
    @ExcelProperty(index = 4)
    private String testDate;
    @ExcelProperty(index = 5)
    private String height;
    @ExcelProperty(index = 6)
    private String weight;
    @ExcelProperty(index = 7)
    private String vitalCapacity;
    @ExcelProperty(index = 8)
    private String run50m;
    @ExcelProperty(index = 9)
    private String standingJump;
    @ExcelProperty(index = 10)
    private String sitReach;
    @ExcelProperty(index = 11)
    private String strengthValue;
    @ExcelProperty(index = 12)
    private String enduranceRun;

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

    public String getSemester() {
        return semester;
    }

    public void setSemester(String semester) {
        this.semester = semester;
    }

    public String getTestDate() {
        return testDate;
    }

    public void setTestDate(String testDate) {
        this.testDate = testDate;
    }

    public String getHeight() {
        return height;
    }

    public void setHeight(String height) {
        this.height = height;
    }

    public String getWeight() {
        return weight;
    }

    public void setWeight(String weight) {
        this.weight = weight;
    }

    public String getVitalCapacity() {
        return vitalCapacity;
    }

    public void setVitalCapacity(String vitalCapacity) {
        this.vitalCapacity = vitalCapacity;
    }

    public String getRun50m() {
        return run50m;
    }

    public void setRun50m(String run50m) {
        this.run50m = run50m;
    }

    public String getStandingJump() {
        return standingJump;
    }

    public void setStandingJump(String standingJump) {
        this.standingJump = standingJump;
    }

    public String getSitReach() {
        return sitReach;
    }

    public void setSitReach(String sitReach) {
        this.sitReach = sitReach;
    }

    public String getStrengthValue() {
        return strengthValue;
    }

    public void setStrengthValue(String strengthValue) {
        this.strengthValue = strengthValue;
    }

    public String getEnduranceRun() {
        return enduranceRun;
    }

    public void setEnduranceRun(String enduranceRun) {
        this.enduranceRun = enduranceRun;
    }
}
