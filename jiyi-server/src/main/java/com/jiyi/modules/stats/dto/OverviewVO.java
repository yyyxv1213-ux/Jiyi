package com.jiyi.modules.stats.dto;

/**
 * 成长总览。
 * 就几个数字，前端做成一排统计卡。
 */
public class OverviewVO {

    private int totalGrowth;
    private int recordCount;
    private int noteCount;
    private int todoTotal;
    private int todoDone;
    private int todoRate;
    private int streakDays;
    private int badgeCount;
    private int goalCount;
    private int goalDoneCount;

    public int getTotalGrowth() {
        return totalGrowth;
    }

    public void setTotalGrowth(int totalGrowth) {
        this.totalGrowth = totalGrowth;
    }

    public int getRecordCount() {
        return recordCount;
    }

    public void setRecordCount(int recordCount) {
        this.recordCount = recordCount;
    }

    public int getNoteCount() {
        return noteCount;
    }

    public void setNoteCount(int noteCount) {
        this.noteCount = noteCount;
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

    public int getTodoRate() {
        return todoRate;
    }

    public void setTodoRate(int todoRate) {
        this.todoRate = todoRate;
    }

    public int getStreakDays() {
        return streakDays;
    }

    public void setStreakDays(int streakDays) {
        this.streakDays = streakDays;
    }

    public int getBadgeCount() {
        return badgeCount;
    }

    public void setBadgeCount(int badgeCount) {
        this.badgeCount = badgeCount;
    }

    public int getGoalCount() {
        return goalCount;
    }

    public void setGoalCount(int goalCount) {
        this.goalCount = goalCount;
    }

    public int getGoalDoneCount() {
        return goalDoneCount;
    }

    public void setGoalDoneCount(int goalDoneCount) {
        this.goalDoneCount = goalDoneCount;
    }
}
