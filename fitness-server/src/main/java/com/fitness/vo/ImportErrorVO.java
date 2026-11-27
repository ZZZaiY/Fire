package com.fitness.vo;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 导入错误行（执行书 6.7）。
 * 结构固定为 row / studentNo / field / msg。
 */
@Schema(description = "导入错误行")
public class ImportErrorVO {

    @Schema(description = "Excel 物理行号（含表头，从 1 开始）")
    private Integer row;

    @Schema(description = "该行学号；无法识别时为空")
    private String studentNo;

    @Schema(description = "出错字段名（数据库字段名）")
    private String field;

    @Schema(description = "错误说明")
    private String msg;

    public ImportErrorVO() {
    }

    public ImportErrorVO(Integer row, String studentNo, String field, String msg) {
        this.row = row;
        this.studentNo = studentNo;
        this.field = field;
        this.msg = msg;
    }

    public Integer getRow() {
        return row;
    }

    public void setRow(Integer row) {
        this.row = row;
    }

    public String getStudentNo() {
        return studentNo;
    }

    public void setStudentNo(String studentNo) {
        this.studentNo = studentNo;
    }

    public String getField() {
        return field;
    }

    public void setField(String field) {
        this.field = field;
    }

    public String getMsg() {
        return msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }
}
