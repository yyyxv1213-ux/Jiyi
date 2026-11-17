package com.jiyi.modules.todo.dto;

import com.jiyi.modules.tag.dto.TagVO;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 待办展示结构。
 * overdue 是后端算好的，前端不用再拿 deadline 跟当前时间去比。
 */
public class TodoVO {

    private Long id;
    private Long goalId;
    private String goalName;
    private Long milestoneId;
    private String title;
    private String description;
    private String priority;
    private LocalDateTime deadline;
    private Integer remindMinutes;
    private Integer done;
    private LocalDateTime doneTime;
    private boolean overdue;
    private LocalDateTime createTime;
    private List<TagVO> tags = new ArrayList<>();

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getGoalId() {
        return goalId;
    }

    public void setGoalId(Long goalId) {
        this.goalId = goalId;
    }

    public String getGoalName() {
        return goalName;
    }

    public void setGoalName(String goalName) {
        this.goalName = goalName;
    }

    public Long getMilestoneId() {
        return milestoneId;
    }

    public void setMilestoneId(Long milestoneId) {
        this.milestoneId = milestoneId;
    }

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

    public Integer getDone() {
        return done;
    }

    public void setDone(Integer done) {
        this.done = done;
    }

    public LocalDateTime getDoneTime() {
        return doneTime;
    }

    public void setDoneTime(LocalDateTime doneTime) {
        this.doneTime = doneTime;
    }

    public boolean isOverdue() {
        return overdue;
    }

    public void setOverdue(boolean overdue) {
        this.overdue = overdue;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }

    public List<TagVO> getTags() {
        return tags;
    }

    public void setTags(List<TagVO> tags) {
        this.tags = tags;
    }
}
