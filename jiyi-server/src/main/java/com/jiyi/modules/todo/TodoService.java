package com.jiyi.modules.todo;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jiyi.common.BizException;
import com.jiyi.common.ErrorCode;
import com.jiyi.common.PageResult;
import com.jiyi.entity.Goal;
import com.jiyi.entity.SysUser;
import com.jiyi.entity.Tag;
import com.jiyi.entity.Todo;
import com.jiyi.entity.TodoTag;
import com.jiyi.mapper.GoalMapper;
import com.jiyi.mapper.SysUserMapper;
import com.jiyi.mapper.TagMapper;
import com.jiyi.mapper.TodoMapper;
import com.jiyi.mapper.TodoTagMapper;
import com.jiyi.modules.tag.dto.TagVO;
import com.jiyi.modules.todo.dto.TodoQuery;
import com.jiyi.modules.todo.dto.TodoRequest;
import com.jiyi.modules.todo.dto.TodoVO;
import com.jiyi.security.SecurityUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 待办。
 * 完成一条加多少成长值是产品定的，先给 2，放常量这里方便以后调。
 */
@Service
public class TodoService {

    /** 完成一条待办给多少成长值 */
    private static final int GROWTH_PER_TODO = 2;

    private final TodoMapper todoMapper;
    private final GoalMapper goalMapper;
    private final SysUserMapper userMapper;
    private final TodoTagMapper todoTagMapper;
    private final TagMapper tagMapper;

    public TodoService(TodoMapper todoMapper, GoalMapper goalMapper, SysUserMapper userMapper,
                       TodoTagMapper todoTagMapper, TagMapper tagMapper) {
        this.todoMapper = todoMapper;
        this.goalMapper = goalMapper;
        this.userMapper = userMapper;
        this.todoTagMapper = todoTagMapper;
        this.tagMapper = tagMapper;
    }

    public PageResult<TodoVO> page(TodoQuery query) {
        Long uid = SecurityUtils.userId();
        LocalDateTime now = LocalDateTime.now();

        LambdaQueryWrapper<Todo> wrapper = new LambdaQueryWrapper<Todo>()
                .eq(Todo::getUserId, uid)
                .eq(query.getGoalId() != null, Todo::getGoalId, query.getGoalId());

        String status = query.getStatus() == null ? "all" : query.getStatus();
        if ("todo".equals(status)) {
            wrapper.eq(Todo::getDone, 0);
        } else if ("done".equals(status)) {
            wrapper.eq(Todo::getDone, 1);
        } else if ("overdue".equals(status)) {
            // 没完成 + 过了截止时间，两个条件都得满足
            wrapper.eq(Todo::getDone, 0).isNotNull(Todo::getDeadline).lt(Todo::getDeadline, now);
        }

        wrapper.orderByAsc(Todo::getDone).orderByAsc(Todo::getDeadline).orderByDesc(Todo::getId);

        IPage<Todo> page = todoMapper.selectPage(new Page<>(query.getCurrent(), query.getSize()), wrapper);
        return PageResult.of(page, toVOList(page.getRecords(), now));
    }

    /**
     * 今明两天要做的 + 已经逾期的，首页和提醒都用这一份。
     */
    public List<TodoVO> dueList() {
        Long uid = SecurityUtils.userId();
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime endOfTomorrow = now.toLocalDate().plusDays(1).atTime(23, 59, 59);

        List<Todo> list = todoMapper.selectList(new LambdaQueryWrapper<Todo>()
                .eq(Todo::getUserId, uid)
                .eq(Todo::getDone, 0)
                .isNotNull(Todo::getDeadline)
                .le(Todo::getDeadline, endOfTomorrow)
                .orderByAsc(Todo::getDeadline));

        return toVOList(list, now);
    }

    @Transactional
    public Long create(TodoRequest request) {
        Long uid = SecurityUtils.userId();
        Todo todo = new Todo();
        todo.setUserId(uid);
        todo.setGoalId(request.getGoalId());
        todo.setMilestoneId(request.getMilestoneId());
        todo.setTitle(request.getTitle().trim());
        todo.setDescription(request.getDescription());
        todo.setPriority(request.getPriority() == null ? "medium" : request.getPriority());
        todo.setDeadline(request.getDeadline());
        todo.setRemindMinutes(request.getRemindMinutes() == null ? 30 : request.getRemindMinutes());
        todo.setDone(0);
        todo.setDeleted(0);
        todoMapper.insert(todo);
        saveTodoTags(todo.getId(), uid, request.getTagIds());
        return todo.getId();
    }

    public void update(Long id, TodoRequest request) {
        Todo todo = requireOwn(id);
        todo.setGoalId(request.getGoalId());
        todo.setMilestoneId(request.getMilestoneId());
        todo.setTitle(request.getTitle().trim());
        todo.setDescription(request.getDescription());
        if (request.getPriority() != null) {
            todo.setPriority(request.getPriority());
        }
        todo.setDeadline(request.getDeadline());
        if (request.getRemindMinutes() != null) {
            todo.setRemindMinutes(request.getRemindMinutes());
        }
        todoMapper.updateById(todo);

        clearTodoTags(id);
        saveTodoTags(id, todo.getUserId(), request.getTagIds());
    }

    @Transactional
    public void delete(Long id) {
        requireOwn(id);
        clearTodoTags(id);
        todoMapper.deleteById(id);
    }

    /**
     * 完成待办。重复点不会重复加成长值。
     */
    @Transactional
    public void complete(Long id) {
        Todo todo = requireOwn(id);
        if (todo.getDone() != null && todo.getDone() == 1) {
            throw new BizException(ErrorCode.TODO_ALREADY_DONE);
        }
        todo.setDone(1);
        todo.setDoneTime(LocalDateTime.now());
        todoMapper.updateById(todo);

        SysUser user = userMapper.selectById(todo.getUserId());
        if (user != null) {
            int total = (user.getTotalGrowth() == null ? 0 : user.getTotalGrowth()) + GROWTH_PER_TODO;
            user.setTotalGrowth(total);
            userMapper.updateById(user);
        }
    }

    /**
     * 撤销完成。成长值也要退回去，不然来回点能刷分。
     */
    @Transactional
    public void reopen(Long id) {
        Todo todo = requireOwn(id);
        if (todo.getDone() == null || todo.getDone() == 0) {
            return;
        }
        todo.setDone(0);
        todo.setDoneTime(null);
        todoMapper.updateById(todo);

        SysUser user = userMapper.selectById(todo.getUserId());
        if (user != null) {
            int total = (user.getTotalGrowth() == null ? 0 : user.getTotalGrowth()) - GROWTH_PER_TODO;
            user.setTotalGrowth(Math.max(total, 0));
            userMapper.updateById(user);
        }
    }

    /**
     * 某个目标下挂的待办，目标详情页要用。
     */
    public List<TodoVO> listByGoal(Long goalId) {
        List<Todo> list = todoMapper.selectList(new LambdaQueryWrapper<Todo>()
                .eq(Todo::getUserId, SecurityUtils.userId())
                .eq(Todo::getGoalId, goalId)
                .orderByAsc(Todo::getDone)
                .orderByAsc(Todo::getDeadline));
        return toVOList(list, LocalDateTime.now());
    }

    private List<TodoVO> toVOList(List<Todo> todos, LocalDateTime now) {
        if (todos.isEmpty()) {
            return new ArrayList<>();
        }
        // 目标名字批量查一次，省得每条待办单独查
        Map<Long, String> goalNames = new HashMap<>();
        Set<Long> goalIds = todos.stream().map(Todo::getGoalId).filter(Objects::nonNull).collect(Collectors.toSet());
        if (!goalIds.isEmpty()) {
            for (Goal goal : goalMapper.selectBatchIds(goalIds)) {
                goalNames.put(goal.getId(), goal.getName());
            }
        }

        // 标签也一次批量捞出来
        Map<Long, List<TagVO>> tagMap = loadTags(todos.stream().map(Todo::getId).collect(Collectors.toList()));

        List<TodoVO> result = new ArrayList<>(todos.size());
        for (Todo todo : todos) {
            TodoVO vo = new TodoVO();
            vo.setId(todo.getId());
            vo.setGoalId(todo.getGoalId());
            vo.setGoalName(todo.getGoalId() == null ? null : goalNames.get(todo.getGoalId()));
            vo.setMilestoneId(todo.getMilestoneId());
            vo.setTitle(todo.getTitle());
            vo.setDescription(todo.getDescription());
            vo.setPriority(todo.getPriority());
            vo.setDeadline(todo.getDeadline());
            vo.setRemindMinutes(todo.getRemindMinutes());
            vo.setDone(todo.getDone());
            vo.setDoneTime(todo.getDoneTime());
            vo.setCreateTime(todo.getCreateTime());
            vo.setTags(tagMap.getOrDefault(todo.getId(), new ArrayList<>()));
            boolean overdue = todo.getDeadline() != null
                    && (todo.getDone() == null || todo.getDone() == 0)
                    && todo.getDeadline().isBefore(now);
            vo.setOverdue(overdue);
            result.add(vo);
        }
        return result;
    }

    /**
     * 某一天完成的待办，时光机用。
     */
    public List<TodoVO> listDoneOn(LocalDate date) {
        Long uid = SecurityUtils.userId();
        LocalDateTime start = date.atStartOfDay();
        LocalDateTime end = date.atTime(23, 59, 59);
        List<Todo> todos = todoMapper.selectList(new LambdaQueryWrapper<Todo>()
                .eq(Todo::getUserId, uid)
                .eq(Todo::getDone, 1)
                .ge(Todo::getDoneTime, start)
                .le(Todo::getDoneTime, end)
                .orderByAsc(Todo::getDoneTime));
        return toVOList(todos, LocalDateTime.now());
    }

    /**
     * 某个标签下的待办，标签聚合页用。
     */
    public List<TodoVO> listByTag(Long tagId, int limit) {
        Long uid = SecurityUtils.userId();
        List<TodoTag> relations = todoTagMapper.selectList(
                new LambdaQueryWrapper<TodoTag>().eq(TodoTag::getTagId, tagId));
        if (relations.isEmpty()) {
            return new ArrayList<>();
        }
        List<Long> ids = relations.stream().map(TodoTag::getTodoId).distinct().collect(Collectors.toList());
        int safeLimit = Math.max(1, Math.min(limit, 50));
        List<Todo> todos = todoMapper.selectList(new LambdaQueryWrapper<Todo>()
                .eq(Todo::getUserId, uid)
                .in(Todo::getId, ids)
                .orderByAsc(Todo::getDone)
                .orderByDesc(Todo::getId)
                .last("LIMIT " + safeLimit));
        return toVOList(todos, LocalDateTime.now());
    }

    private Map<Long, List<TagVO>> loadTags(List<Long> todoIds) {
        Map<Long, List<TagVO>> result = new HashMap<>();
        if (todoIds == null || todoIds.isEmpty()) {
            return result;
        }
        List<TodoTag> relations = todoTagMapper.selectList(
                new LambdaQueryWrapper<TodoTag>().in(TodoTag::getTodoId, todoIds));
        if (relations.isEmpty()) {
            return result;
        }
        Set<Long> tagIds = relations.stream().map(TodoTag::getTagId).collect(Collectors.toSet());
        Map<Long, Tag> tagIndex = new HashMap<>();
        for (Tag tag : tagMapper.selectBatchIds(tagIds)) {
            tagIndex.put(tag.getId(), tag);
        }
        for (TodoTag relation : relations) {
            Tag tag = tagIndex.get(relation.getTagId());
            if (tag == null) {
                continue;
            }
            result.computeIfAbsent(relation.getTodoId(), k -> new ArrayList<>())
                    .add(new TagVO(tag.getId(), tag.getName(), tag.getColor()));
        }
        return result;
    }

    private void saveTodoTags(Long todoId, Long uid, List<Long> tagIds) {
        if (tagIds == null || tagIds.isEmpty()) {
            return;
        }
        List<Tag> ownTags = tagMapper.selectList(new LambdaQueryWrapper<Tag>()
                .eq(Tag::getUserId, uid)
                .in(Tag::getId, new ArrayList<>(new java.util.HashSet<>(tagIds))));
        for (Tag tag : ownTags) {
            todoTagMapper.insert(new TodoTag(todoId, tag.getId()));
        }
    }

    private void clearTodoTags(Long todoId) {
        todoTagMapper.delete(new LambdaQueryWrapper<TodoTag>().eq(TodoTag::getTodoId, todoId));
    }

    private Todo requireOwn(Long id) {
        Todo todo = todoMapper.selectById(id);
        if (todo == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND);
        }
        if (!todo.getUserId().equals(SecurityUtils.userId())) {
            throw new BizException(ErrorCode.FORBIDDEN);
        }
        return todo;
    }
}
