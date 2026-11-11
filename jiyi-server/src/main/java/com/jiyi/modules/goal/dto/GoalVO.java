package com.jiyi.modules.goal.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 目标展示结构。
 * 倒计时拆成天/时/分直接给前端，进度也是后端算好的百分比，
 * 免得前端每个页面都写一遍同样的计算。
 */
public class GoalVO {

    private Long id;
    private String name;
    private String description;
    private String themeColor;
    private LocalDate deadline;
    private String status;

    /** 倒计时 */
    private long daysLeft;
    private long hoursLeft;
    private long minutesLeft;
    private boolean expired;

    /** 进度：由关联待办完成度算出来 */
    private int todoTotal;
    private int todoDone;
    private int percent;

    private int milestoneTotal;
    private int milestoneDone;

    private LocalDateTime createTime;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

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

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public long getDaysLeft() {
        return daysLeft;
    }

    public void setDaysLeft(long daysLeft) {
        this.daysLeft = daysLeft;
    }

    public long getHoursLeft() {
        return hoursLeft;
    }

    public void setHoursLeft(long hoursLeft) {
        this.hoursLeft = hoursLeft;
    }

    public long getMinutesLeft() {
        return minutesLeft;
    }

    public void setMinutesLeft(long minutesLeft) {
        this.minutesLeft = minutesLeft;
    }

    public boolean isExpired() {
        return expired;
    }

    public void setExpired(boolean expired) {
        this.expired = expired;
    }

    public int getTodoTotal() {
        return todoTotal;
    }

    public void setTodoTotal(int todoTotal) {
        this.todoTotal = todoTotal;
    }

    public int getTodoDone() {
        return todoDone;
    }

    public void setTodoDone(int todoDone) {
        this.todoDone = todoDone;
    }

    public int getPercent() {
        return percent;
    }

    public void setPercent(int percent) {
        this.percent = percent;
    }

    public int getMilestoneTotal() {
        return milestoneTotal;
    }

    public void setMilestoneTotal(int milestoneTotal) {
        this.milestoneTotal = milestoneTotal;
    }

    public int getMilestoneDone() {
        return milestoneDone;
    }

    public void setMilestoneDone(int milestoneDone) {
        this.milestoneDone = milestoneDone;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }
}
