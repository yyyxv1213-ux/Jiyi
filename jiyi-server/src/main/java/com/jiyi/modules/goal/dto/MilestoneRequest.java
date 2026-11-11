package com.jiyi.modules.goal.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import java.time.LocalDate;

/**
 * 里程碑入参。plan_date 可以不填，不填就只按排序展示。
 */
public class MilestoneRequest {

    @NotBlank(message = "里程碑名称不能为空")
    @Size(max = 100, message = "里程碑名称最多 100 个字")
    private String name;

    private LocalDate planDate;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public LocalDate getPlanDate() {
        return planDate;
    }

    public void setPlanDate(LocalDate planDate) {
        this.planDate = planDate;
    }
}
