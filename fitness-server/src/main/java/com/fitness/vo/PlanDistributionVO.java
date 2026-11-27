package com.fitness.vo;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 运动方案打卡分布项（#33 planDistribution）。
 * 设计稿未给出元素结构，按“方案 + 打卡次数”定义，按打卡次数降序。
 */
@Schema(description = "方案打卡分布项")
public class PlanDistributionVO {

    private Long planId;
    private String planTitle;
    @Schema(description = "该方案打卡次数")
    private long count;

    public PlanDistributionVO() {
    }

    public PlanDistributionVO(Long planId, String planTitle, long count) {
        this.planId = planId;
        this.planTitle = planTitle;
        this.count = count;
    }

    public Long getPlanId() {
        return planId;
    }

    public void setPlanId(Long planId) {
        this.planId = planId;
    }

    public String getPlanTitle() {
        return planTitle;
    }

    public void setPlanTitle(String planTitle) {
        this.planTitle = planTitle;
    }

    public long getCount() {
        return count;
    }

    public void setCount(long count) {
        this.count = count;
    }
}
