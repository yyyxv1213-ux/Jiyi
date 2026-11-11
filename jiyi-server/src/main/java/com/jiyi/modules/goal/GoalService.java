package com.jiyi.modules.goal;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.jiyi.common.BizException;
import com.jiyi.common.ErrorCode;
import com.jiyi.entity.Goal;
import com.jiyi.entity.Milestone;
import com.jiyi.entity.Todo;
import com.jiyi.mapper.GoalMapper;
import com.jiyi.mapper.MilestoneMapper;
import com.jiyi.mapper.TodoMapper;
import com.jiyi.modules.goal.dto.GoalDetailVO;
import com.jiyi.modules.goal.dto.GoalRequest;
import com.jiyi.modules.goal.dto.GoalVO;
import com.jiyi.modules.goal.dto.MilestoneRequest;
import com.jiyi.modules.goal.dto.MilestoneVO;
import com.jiyi.modules.todo.TodoService;
import com.jiyi.security.SecurityUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 目标。
 *
 * 这里是整个系统里我觉得最有意思的一块：
 * 目标本身不存进度，进度是拿它下面挂着的待办实时算出来的。
 * 好处是待办一勾选进度就变了，不用手动维护；坏处是列表页会多几次 count 查询，
 * 不过目标数量一般就几个，这个代价可以接受。
 */
@Service
public class GoalService {

    private final GoalMapper goalMapper;
    private final MilestoneMapper milestoneMapper;
    private final TodoMapper todoMapper;
    private final TodoService todoService;

    public GoalService(GoalMapper goalMapper, MilestoneMapper milestoneMapper,
                       TodoMapper todoMapper, TodoService todoService) {
        this.goalMapper = goalMapper;
        this.milestoneMapper = milestoneMapper;
        this.todoMapper = todoMapper;
        this.todoService = todoService;
    }

    public List<GoalVO> list() {
        Long uid = SecurityUtils.userId();
        List<Goal> goals = goalMapper.selectList(new LambdaQueryWrapper<Goal>()
                .eq(Goal::getUserId, uid)
                // 进行中的排前面，归档的沉底
                .orderByAsc(Goal::getStatus)
                .orderByAsc(Goal::getDeadline));

        List<GoalVO> result = new ArrayList<>(goals.size());
        for (Goal goal : goals) {
            GoalVO vo = new GoalVO();
            fillBase(vo, goal);
            fillCountdown(vo, goal.getDeadline());
            fillProgress(vo, goal.getId());
            result.add(vo);
        }
        return result;
    }

    public GoalDetailVO detail(Long id) {
        Goal goal = requireOwn(id);
        GoalDetailVO vo = new GoalDetailVO();
        fillBase(vo, goal);
        fillCountdown(vo, goal.getDeadline());
        fillProgress(vo, goal.getId());
        vo.setMilestones(loadMilestoneVOs(goal.getId()));
        vo.setTodos(todoService.listByGoal(goal.getId()));
        return vo;
    }

    @Transactional
    public Long create(GoalRequest request) {
        if (request.getDeadline() == null) {
            throw new BizException(ErrorCode.PARAM_INVALID.getCode(), "目标得有个截止日期，不然倒计时没法算");
        }
        Long uid = SecurityUtils.userId();
        Goal goal = new Goal();
        goal.setUserId(uid);
        goal.setName(request.getName().trim());
        goal.setDescription(request.getDescription());
        goal.setThemeColor(request.getThemeColor() == null ? "#5B8C7B" : request.getThemeColor());
        goal.setDeadline(request.getDeadline());
        goal.setStatus("doing");
        goal.setDeleted(0);
        goalMapper.insert(goal);

        // 新建的时候一起把里程碑写进去
        if (request.getMilestones() != null) {
            int sort = 1;
            for (MilestoneRequest ms : request.getMilestones()) {
                insertMilestone(goal.getId(), uid, ms.getName(), ms.getPlanDate(), sort++);
            }
        }
        return goal.getId();
    }

    public void update(Long id, GoalRequest request) {
        Goal goal = requireOwn(id);
        goal.setName(request.getName().trim());
        goal.setDescription(request.getDescription());
        if (request.getThemeColor() != null) {
            goal.setThemeColor(request.getThemeColor());
        }
        if (request.getDeadline() != null) {
            goal.setDeadline(request.getDeadline());
        }
        if (request.getStatus() != null) {
            goal.setStatus(request.getStatus());
            if ("done".equals(request.getStatus())) {
                goal.setFinishTime(LocalDateTime.now());
            }
        }
        goalMapper.updateById(goal);
    }

    @Transactional
    public void delete(Long id) {
        requireOwn(id);
        // 把挂在这个目标上的待办解绑，但待办本身留着，用户可能还想用
        todoMapper.update(null, new LambdaUpdateWrapper<Todo>()
                .eq(Todo::getGoalId, id)
                .eq(Todo::getUserId, SecurityUtils.userId())
                .set(Todo::getGoalId, null)
                .set(Todo::getMilestoneId, null));
        milestoneMapper.delete(new LambdaQueryWrapper<Milestone>().eq(Milestone::getGoalId, id));
        goalMapper.deleteById(id);
    }

    public Long addMilestone(Long goalId, MilestoneRequest request) {
        Goal goal = requireOwn(goalId);
        Long count = milestoneMapper.selectCount(new LambdaQueryWrapper<Milestone>()
                .eq(Milestone::getGoalId, goalId));
        int sort = count == null ? 1 : count.intValue() + 1;
        Milestone milestone = insertMilestone(goalId, goal.getUserId(), request.getName(), request.getPlanDate(), sort);
        return milestone.getId();
    }

    /**
     * 标记里程碑达成。达成时间顺手记一下，目标时间线要按这个排。
     */
    public void finishMilestone(Long goalId, Long milestoneId) {
        requireOwn(goalId);
        Milestone milestone = milestoneMapper.selectById(milestoneId);
        if (milestone == null || !milestone.getGoalId().equals(goalId)) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND);
        }
        milestone.setDone(1);
        milestone.setDoneTime(LocalDateTime.now());
        milestoneMapper.updateById(milestone);
    }

    public void removeMilestone(Long goalId, Long milestoneId) {
        requireOwn(goalId);
        Milestone milestone = milestoneMapper.selectById(milestoneId);
        if (milestone == null || !milestone.getGoalId().equals(goalId)) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND);
        }
        // 里程碑下面的待办挪回目标层面，不清掉
        todoMapper.update(null, new LambdaUpdateWrapper<Todo>()
                .eq(Todo::getMilestoneId, milestoneId)
                .set(Todo::getMilestoneId, null));
        milestoneMapper.deleteById(milestoneId);
    }

    /**
     * 把目标直接标记成完成。
     */
    public void finishGoal(Long id) {
        Goal goal = requireOwn(id);
        goal.setStatus("done");
        goal.setFinishTime(LocalDateTime.now());
        goalMapper.updateById(goal);
    }

    private void fillBase(GoalVO vo, Goal goal) {
        vo.setId(goal.getId());
        vo.setName(goal.getName());
        vo.setDescription(goal.getDescription());
        vo.setThemeColor(goal.getThemeColor());
        vo.setDeadline(goal.getDeadline());
        vo.setStatus(goal.getStatus());
        vo.setCreateTime(goal.getCreateTime());
    }

    /**
     * 倒计时按截止当天 23:59:59 算，不然用户会觉得"明明是今天到期，怎么已经显示过期了"。
     */
    private void fillCountdown(GoalVO vo, LocalDate deadline) {
        if (deadline == null) {
            vo.setExpired(true);
            return;
        }
        LocalDateTime end = deadline.atTime(23, 59, 59);
        Duration duration = Duration.between(LocalDateTime.now(), end);
        if (duration.isNegative()) {
            vo.setExpired(true);
            vo.setDaysLeft(0);
            vo.setHoursLeft(0);
            vo.setMinutesLeft(0);
            return;
        }
        vo.setExpired(false);
        vo.setDaysLeft(duration.toDays());
        vo.setHoursLeft(duration.toHours() % 24);
        vo.setMinutesLeft(duration.toMinutes() % 60);
    }

    private void fillProgress(GoalVO vo, Long goalId) {
        Long total = todoMapper.selectCount(new LambdaQueryWrapper<Todo>().eq(Todo::getGoalId, goalId));
        Long done = todoMapper.selectCount(new LambdaQueryWrapper<Todo>()
                .eq(Todo::getGoalId, goalId)
                .eq(Todo::getDone, 1));
        int totalInt = total == null ? 0 : total.intValue();
        int doneInt = done == null ? 0 : done.intValue();
        vo.setTodoTotal(totalInt);
        vo.setTodoDone(doneInt);
        vo.setPercent(totalInt == 0 ? 0 : (int) Math.round(doneInt * 100.0 / totalInt));

        Long msTotal = milestoneMapper.selectCount(new LambdaQueryWrapper<Milestone>()
                .eq(Milestone::getGoalId, goalId));
        Long msDone = milestoneMapper.selectCount(new LambdaQueryWrapper<Milestone>()
                .eq(Milestone::getGoalId, goalId)
                .eq(Milestone::getDone, 1));
        vo.setMilestoneTotal(msTotal == null ? 0 : msTotal.intValue());
        vo.setMilestoneDone(msDone == null ? 0 : msDone.intValue());
    }

    private List<MilestoneVO> loadMilestoneVOs(Long goalId) {
        List<Milestone> milestones = milestoneMapper.selectList(new LambdaQueryWrapper<Milestone>()
                .eq(Milestone::getGoalId, goalId)
                .orderByAsc(Milestone::getSortNo)
                .orderByAsc(Milestone::getId));

        List<MilestoneVO> result = new ArrayList<>(milestones.size());
        for (Milestone milestone : milestones) {
            MilestoneVO vo = new MilestoneVO();
            vo.setId(milestone.getId());
            vo.setName(milestone.getName());
            vo.setPlanDate(milestone.getPlanDate());
            vo.setDone(milestone.getDone());
            vo.setDoneTime(milestone.getDoneTime());
            vo.setSortNo(milestone.getSortNo());

            Long total = todoMapper.selectCount(new LambdaQueryWrapper<Todo>()
                    .eq(Todo::getMilestoneId, milestone.getId()));
            Long done = todoMapper.selectCount(new LambdaQueryWrapper<Todo>()
                    .eq(Todo::getMilestoneId, milestone.getId())
                    .eq(Todo::getDone, 1));
            vo.setTodoTotal(total == null ? 0 : total.intValue());
            vo.setTodoDone(done == null ? 0 : done.intValue());
            result.add(vo);
        }
        return result;
    }

    private Milestone insertMilestone(Long goalId, Long uid, String name, LocalDate planDate, int sortNo) {
        Milestone milestone = new Milestone();
        milestone.setGoalId(goalId);
        milestone.setUserId(uid);
        milestone.setName(name.trim());
        milestone.setPlanDate(planDate);
        milestone.setDone(0);
        milestone.setSortNo(sortNo);
        milestoneMapper.insert(milestone);
        return milestone;
    }

    private Goal requireOwn(Long id) {
        Goal goal = goalMapper.selectById(id);
        if (goal == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND);
        }
        if (!goal.getUserId().equals(SecurityUtils.userId())) {
            throw new BizException(ErrorCode.FORBIDDEN);
        }
        return goal;
    }
}
