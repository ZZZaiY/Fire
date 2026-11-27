package com.fitness.vo;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.ArrayList;
import java.util.List;

/**
 * Excel 导入结果（执行书 6.7）。
 * 字段名固定为 total / success / failed / errors / warnings。
 * warnings 为 6.7 第 5 条“空值项跳过计分要有提示”的承载字段，设计稿未列出但语义必需。
 */
@Schema(description = "Excel 导入结果")
public class ImportResultVO {

    @Schema(description = "有效数据行数（不含空行）")
    private Integer total = 0;

    @Schema(description = "成功行数")
    private Integer success = 0;

    @Schema(description = "失败行数")
    private Integer failed = 0;

    @Schema(description = "错误行明细")
    private List<ImportErrorVO> errors = new ArrayList<>();

    @Schema(description = "非阻断提示（如空值项跳过计分）")
    private List<String> warnings = new ArrayList<>();

    public Integer getTotal() {
        return total;
    }

    public void setTotal(Integer total) {
        this.total = total;
    }

    public Integer getSuccess() {
        return success;
    }

    public void setSuccess(Integer success) {
        this.success = success;
    }

    public Integer getFailed() {
        return failed;
    }

    public void setFailed(Integer failed) {
        this.failed = failed;
    }

    public List<ImportErrorVO> getErrors() {
        return errors;
    }

    public void setErrors(List<ImportErrorVO> errors) {
        this.errors = errors;
    }

    public List<String> getWarnings() {
        return warnings;
    }

    public void setWarnings(List<String> warnings) {
        this.warnings = warnings;
    }
}
