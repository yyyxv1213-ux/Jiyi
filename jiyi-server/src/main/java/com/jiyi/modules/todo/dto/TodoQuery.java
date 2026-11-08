package com.jiyi.modules.todo.dto;

/**
 * 待办查询条件。
 * status 支持 all / todo / done / overdue，默认全部。
 */
public class TodoQuery {

    private long current = 1;
    private long size = 20;
    private String status = "all";
    private Long goalId;

    public long getCurrent() {
        return current;
    }

    public void setCurrent(long current) {
        this.current = current;
    }

    public long getSize() {
        return size;
    }

    public void setSize(long size) {
        this.size = size;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Long getGoalId() {
        return goalId;
    }

    public void setGoalId(Long goalId) {
        this.goalId = goalId;
    }
}
