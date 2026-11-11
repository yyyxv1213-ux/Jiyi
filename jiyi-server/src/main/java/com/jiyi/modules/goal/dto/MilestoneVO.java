package com.jiyi.modules.goal.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 里程碑展示结构。
 * 带上下面挂了几个待办、完成几个，前端画节点的时候能顺带显示进度。
 */
public class MilestoneVO {

    private Long id;
    private String name;
    private LocalDate planDate;
    private Integer done;
    private LocalDateTime doneTime;
    private Integer sortNo;
    private Integer todoTotal;
    private Integer todoDone;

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

    public LocalDate getPlanDate() {
        return planDate;
    }

    public void setPlanDate(LocalDate planDate) {
        this.planDate = planDate;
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

    public Integer getSortNo() {
        return sortNo;
    }

    public void setSortNo(Integer sortNo) {
        this.sortNo = sortNo;
    }

    public Integer getTodoTotal() {
        return todoTotal;
    }

    public void setTodoTotal(Integer todoTotal) {
        this.todoTotal = todoTotal;
    }

    public Integer getTodoDone() {
        return todoDone;
    }

    public void setTodoDone(Integer todoDone) {
        this.todoDone = todoDone;
    }
}
