package com.jiyi.modules.goal.controller;

import com.jiyi.common.Result;
import com.jiyi.modules.goal.GoalService;
import com.jiyi.modules.goal.dto.GoalDetailVO;
import com.jiyi.modules.goal.dto.GoalRequest;
import com.jiyi.modules.goal.dto.GoalVO;
import com.jiyi.modules.goal.dto.MilestoneRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "目标")
@RestController
@RequestMapping("/api/goals")
public class GoalController {

    private final GoalService goalService;

    public GoalController(GoalService goalService) {
        this.goalService = goalService;
    }

    @Operation(summary = "目标列表（带倒计时和进度）")
    @GetMapping
    public Result<List<GoalVO>> list() {
        return Result.ok(goalService.list());
    }

    @Operation(summary = "目标详情（里程碑 + 待办）")
    @GetMapping("/{id}")
    public Result<GoalDetailVO> detail(@PathVariable Long id) {
        return Result.ok(goalService.detail(id));
    }

    @Operation(summary = "新建目标，可带里程碑")
    @PostMapping
    public Result<Long> create(@Validated @RequestBody GoalRequest request) {
        return Result.ok(goalService.create(request));
    }

    @Operation(summary = "编辑目标")
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @Validated @RequestBody GoalRequest request) {
        goalService.update(id, request);
        return Result.ok();
    }

    @Operation(summary = "删除目标")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        goalService.delete(id);
        return Result.ok();
    }

    @Operation(summary = "直接标记目标完成")
    @PutMapping("/{id}/finish")
    public Result<Void> finish(@PathVariable Long id) {
        goalService.finishGoal(id);
        return Result.ok();
    }

    @Operation(summary = "给目标加里程碑")
    @PostMapping("/{id}/milestones")
    public Result<Long> addMilestone(@PathVariable Long id, @Validated @RequestBody MilestoneRequest request) {
        return Result.ok(goalService.addMilestone(id, request));
    }

    @Operation(summary = "里程碑达成")
    @PutMapping("/{id}/milestones/{milestoneId}/done")
    public Result<Void> finishMilestone(@PathVariable Long id, @PathVariable Long milestoneId) {
        goalService.finishMilestone(id, milestoneId);
        return Result.ok();
    }

    @Operation(summary = "删除里程碑")
    @DeleteMapping("/{id}/milestones/{milestoneId}")
    public Result<Void> removeMilestone(@PathVariable Long id, @PathVariable Long milestoneId) {
        goalService.removeMilestone(id, milestoneId);
        return Result.ok();
    }
}
