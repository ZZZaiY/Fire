package com.fitness.dto;

import com.alibaba.excel.annotation.ExcelProperty;

/**
 * 学生导入 Excel 行（7 列，索引与模板一致）
 */
public class StudentExcelRow {

    @ExcelProperty(value = "学号", index = 0)
    private String studentNo;

    @ExcelProperty(value = "姓名", index = 1)
    private String name;

    @ExcelProperty(value = "性别（男/女）", index = 2)
    private String gender;

    @ExcelProperty(value = "年级（大一~大四）", index = 3)
    private String grade;

    @ExcelProperty(value = "班级", index = 4)
    private String className;

    @ExcelProperty(value = "学院", index = 5)
    private String college;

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

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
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
}
