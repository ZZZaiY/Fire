package com.fitness.excel;

import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import com.fitness.dto.StudentExcelRow;

import java.util.ArrayList;
import java.util.List;

/**
 * 学生导入监听器：只负责按行读取并记录物理行号，
 * 具体校验与入库在 Service 中完成；单行异常不影响后续行。
 */
public class StudentImportListener extends AnalysisEventListener<StudentExcelRow> {

    private final List<RowData> rows = new ArrayList<>();

    @Override
    public void invoke(StudentExcelRow row, AnalysisContext context) {
        if (isBlankRow(row)) {
            return;
        }
        rows.add(new RowData(context.readRowHolder().getRowIndex() + 1, row));
    }

    @Override
    public void doAfterAllAnalysed(AnalysisContext context) {
        // 全部解析完成后由 Service 统一校验入库
    }

    private boolean isBlankRow(StudentExcelRow row) {
        return trim(row.getStudentNo()).isEmpty() && trim(row.getName()).isEmpty()
                && trim(row.getGender()).isEmpty() && trim(row.getGrade()).isEmpty()
                && trim(row.getClassName()).isEmpty() && trim(row.getCollege()).isEmpty();
    }

    private String trim(String value) {
        return value == null ? "" : value.trim();
    }

    public List<RowData> getRows() {
        return rows;
    }

    /** Excel 行号 + 行数据 */
    public static class RowData {
        private final int rowNum;
        private final StudentExcelRow row;

        public RowData(int rowNum, StudentExcelRow row) {
            this.rowNum = rowNum;
            this.row = row;
        }

        public int getRowNum() {
            return rowNum;
        }

        public StudentExcelRow getRow() {
            return row;
        }
    }
}
