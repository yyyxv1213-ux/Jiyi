package com.jiyi.modules.todo.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;
import java.time.LocalDateTime;

/**
 * 待办新建/编辑入参。
 * goalId 和 milestoneId 都可以为空，空的话就是一条独立的待办。
 */
public class TodoRequest {

    @NotBlank(message = "待办内容不能为空")
    @Size(max = 200, message = "标题最多 200 个字")
    private String title;

    @Size(max = 500, message = "说明最多 500 个字")
    private String description;

    @Pattern(regexp = "high|medium|low", message = "优先级只能是 high/medium/low")
    private String priority;

    private LocalDateTime deadline;

    /** 提前多少分钟提醒 */
    private Integer remindMinutes;

    private Long goalId;

    private Long milestoneId;

    /** 挂的标签，可不传 */
    private java.util.List<Long> tagIds;

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getPriority() {
        return priority;
    }

    public void setPriority(String priority) {
        this.priority = priority;
    }

    public LocalDateTime getDeadline() {
        return deadline;
    }

    public void setDeadline(LocalDateTime deadline) {
        this.deadline = deadline;
    }

    public Integer getRemindMinutes() {
        return remindMinutes;
    }

    public void setRemindMinutes(Integer remindMinutes) {
        this.remindMinutes = remindMinutes;
    }

    public Long getGoalId() {
        return goalId;
    }

    public void setGoalId(Long goalId) {
        this.goalId = goalId;
    }

    public Long getMilestoneId() {
        return milestoneId;
    }

    public void setMilestoneId(Long milestoneId) {
        this.milestoneId = milestoneId;
    }

    public java.util.List<Long> getTagIds() {
        return tagIds;
    }

    public void setTagIds(java.util.List<Long> tagIds) {
        this.tagIds = tagIds;
    }
}
