package com.jiyi.modules.goal.dto;

import com.jiyi.modules.todo.dto.TodoVO;

import java.util.ArrayList;
import java.util.List;

/**
 * 目标详情：在列表字段基础上多带里程碑时间线和关联待办。
 */
public class GoalDetailVO extends GoalVO {

    private List<MilestoneVO> milestones = new ArrayList<>();

    private List<TodoVO> todos = new ArrayList<>();

    public List<MilestoneVO> getMilestones() {
        return milestones;
    }

    public void setMilestones(List<MilestoneVO> milestones) {
        this.milestones = milestones;
    }

    public List<TodoVO> getTodos() {
        return todos;
    }

    public void setTodos(List<TodoVO> todos) {
        this.todos = todos;
    }
}
