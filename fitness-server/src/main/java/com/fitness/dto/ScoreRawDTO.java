package com.fitness.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.math.BigDecimal;

/**
 * 体测原始测量值（录入 / 导入共用）。
 * 数值区间与执行书 6.7 的校验规则一致。
 */
@Schema(description = "体测原始测量值")
public class ScoreRawDTO {

    @Schema(description = "身高 cm，100~250")
    @NotNull(message = "身高不能为空")
    @DecimalMin(value = "100", message = "身高应在 100~250 之间")
    @DecimalMax(value = "250", message = "身高应在 100~250 之间")
    private BigDecimal height;

    @Schema(description = "体重 kg，25~200")
    @NotNull(message = "体重不能为空")
    @DecimalMin(value = "25", message = "体重应在 25~200 之间")
    @DecimalMax(value = "200", message = "体重应在 25~200 之间")
    private BigDecimal weight;

    @Schema(description = "肺活量 ml，500~9999")
    @NotNull(message = "肺活量不能为空")
    @Min(value = 500, message = "肺活量应在 500~9999 之间")
    @Max(value = 9999, message = "肺活量应在 500~9999 之间")
    private Integer vitalCapacity;

    @Schema(description = "50 米跑（秒），5~20")
    @NotNull(message = "50米跑不能为空")
    @DecimalMin(value = "5", message = "50米跑应在 5~20 秒之间")
    @DecimalMax(value = "20", message = "50米跑应在 5~20 秒之间")
    private BigDecimal run50m;

    @Schema(description = "立定跳远 cm，30~400")
    @NotNull(message = "立定跳远不能为空")
    @Min(value = 30, message = "立定跳远应在 30~400 之间")
    @Max(value = 400, message = "立定跳远应在 30~400 之间")
    private Integer standingJump;

    @Schema(description = "坐位体前屈 cm，-30~40")
    @NotNull(message = "坐位体前屈不能为空")
    @DecimalMin(value = "-30", message = "坐位体前屈应在 -30~40 之间")
    @DecimalMax(value = "40", message = "坐位体前屈应在 -30~40 之间")
    private BigDecimal sitReach;

    @Schema(description = "力量：男引体向上 / 女仰卧起坐，0~100")
    @NotNull(message = "力量不能为空")
    @Min(value = 0, message = "力量应在 0~100 之间")
    @Max(value = 100, message = "力量应在 0~100 之间")
    private Integer strengthValue;

    @Schema(description = "耐力跑 mm:ss", example = "3:45")
    @NotNull(message = "耐力跑不能为空")
    @Pattern(regexp = "^\\d{1,2}:\\d{2}$", message = "耐力跑格式应为 mm:ss，且分钟≤30、秒≤59")
    private String enduranceRun;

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

    public Integer getVitalCapacity() {
        return vitalCapacity;
    }

    public void setVitalCapacity(Integer vitalCapacity) {
        this.vitalCapacity = vitalCapacity;
    }

    public BigDecimal getRun50m() {
        return run50m;
    }

    public void setRun50m(BigDecimal run50m) {
        this.run50m = run50m;
    }

    public Integer getStandingJump() {
        return standingJump;
    }

    public void setStandingJump(Integer standingJump) {
        this.standingJump = standingJump;
    }

    public BigDecimal getSitReach() {
        return sitReach;
    }

    public void setSitReach(BigDecimal sitReach) {
        this.sitReach = sitReach;
    }

    public Integer getStrengthValue() {
        return strengthValue;
    }

    public void setStrengthValue(Integer strengthValue) {
        this.strengthValue = strengthValue;
    }

    public String getEnduranceRun() {
        return enduranceRun;
    }

    public void setEnduranceRun(String enduranceRun) {
        this.enduranceRun = enduranceRun;
    }
}
