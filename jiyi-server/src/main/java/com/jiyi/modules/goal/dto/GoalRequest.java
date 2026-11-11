package com.jiyi.modules.goal.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import java.time.LocalDate;
import java.util.List;

/**
 * 目标新建/编辑入参。
 * 新建的时候可以顺手把里程碑一起传进来，前端在那个页面上是一次性填完的。
 */
public class GoalRequest {

    @NotBlank(message = "目标名称不能为空")
    @Size(max = 100, message = "目标名称最多 100 个字")
    private String name;

    @Size(max = 500, message = "说明最多 500 个字")
    private String description;

    private String themeColor;

    private LocalDate deadline;

    /** 只在新建时生效 */
    private List<MilestoneRequest> milestones;

    /** 编辑时用，直接改状态：doing / done / archived */
    private String status;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getThemeColor() {
        return themeColor;
    }

    public void setThemeColor(String themeColor) {
        this.themeColor = themeColor;
    }

    public LocalDate getDeadline() {
        return deadline;
    }

    public void setDeadline(LocalDate deadline) {
        this.deadline = deadline;
    }

    public List<MilestoneRequest> getMilestones() {
        return milestones;
    }

    public void setMilestones(List<MilestoneRequest> milestones) {
        this.milestones = milestones;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
