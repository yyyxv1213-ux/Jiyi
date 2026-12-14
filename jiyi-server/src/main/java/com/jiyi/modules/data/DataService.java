package com.jiyi.modules.data;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.jiyi.common.BizException;
import com.jiyi.common.ErrorCode;
import com.jiyi.entity.GrowthRecord;
import com.jiyi.entity.Goal;
import com.jiyi.entity.Milestone;
import com.jiyi.entity.Note;
import com.jiyi.entity.NoteBook;
import com.jiyi.entity.NoteTag;
import com.jiyi.entity.RecordTag;
import com.jiyi.entity.SysUser;
import com.jiyi.entity.Tag;
import com.jiyi.entity.Todo;
import com.jiyi.entity.TodoTag;
import com.jiyi.mapper.GoalMapper;
import com.jiyi.mapper.GrowthRecordMapper;
import com.jiyi.mapper.MilestoneMapper;
import com.jiyi.mapper.NoteBookMapper;
import com.jiyi.mapper.NoteMapper;
import com.jiyi.mapper.NoteTagMapper;
import com.jiyi.mapper.RecordTagMapper;
import com.jiyi.mapper.SysUserMapper;
import com.jiyi.mapper.TagMapper;
import com.jiyi.mapper.TodoMapper;
import com.jiyi.mapper.TodoTagMapper;
import com.jiyi.mapper.UserBadgeMapper;
import com.jiyi.modules.data.dto.BackupVO;
import com.jiyi.modules.data.dto.BackupVO.*;
import com.jiyi.security.SecurityUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 数据备份、恢复和清空。
 *
 * 备份格式刻意做成"名字驱动"而不是 id 驱动，
 * 不然换个库导入之后，各种关联 id 全对不上，数据就散了。
 */
@Service
public class DataService {

    private static final DateTimeFormatter DATE_TIME_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final SysUserMapper userMapper;
    private final TagMapper tagMapper;
    private final GrowthRecordMapper recordMapper;
    private final RecordTagMapper recordTagMapper;
    private final NoteBookMapper noteBookMapper;
    private final NoteMapper noteMapper;
    private final NoteTagMapper noteTagMapper;
    private final GoalMapper goalMapper;
    private final MilestoneMapper milestoneMapper;
    private final TodoMapper todoMapper;
    private final TodoTagMapper todoTagMapper;
    private final UserBadgeMapper userBadgeMapper;

    public DataService(SysUserMapper userMapper, TagMapper tagMapper, GrowthRecordMapper recordMapper,
                       RecordTagMapper recordTagMapper, NoteBookMapper noteBookMapper, NoteMapper noteMapper,
                       NoteTagMapper noteTagMapper, GoalMapper goalMapper, MilestoneMapper milestoneMapper,
                       TodoMapper todoMapper, TodoTagMapper todoTagMapper, UserBadgeMapper userBadgeMapper) {
        this.userMapper = userMapper;
        this.tagMapper = tagMapper;
        this.recordMapper = recordMapper;
        this.recordTagMapper = recordTagMapper;
        this.noteBookMapper = noteBookMapper;
        this.noteMapper = noteMapper;
        this.noteTagMapper = noteTagMapper;
        this.goalMapper = goalMapper;
        this.milestoneMapper = milestoneMapper;
        this.todoMapper = todoMapper;
        this.todoTagMapper = todoTagMapper;
        this.userBadgeMapper = userBadgeMapper;
    }

    public BackupVO export() {
        Long uid = SecurityUtils.userId();
        SysUser user = userMapper.selectById(uid);

        BackupVO backup = new BackupVO();
        backup.username = user == null ? null : user.getUsername();
        backup.totalGrowth = user == null ? 0 : user.getTotalGrowth();
        backup.exportedAt = LocalDateTime.now().format(DATE_TIME_FMT);

        // ---- 标签：顺手建个 id -> 名字 的索引，后面关联都用得上 ----
        List<Tag> tags = tagMapper.selectList(new LambdaQueryWrapper<Tag>().eq(Tag::getUserId, uid));
        Map<Long, String> tagNameIndex = new HashMap<>();
        for (Tag tag : tags) {
            tagNameIndex.put(tag.getId(), tag.getName());
            TagItem item = new TagItem();
            item.name = tag.getName();
            item.color = tag.getColor();
            backup.tags.add(item);
        }

        // ---- 记录 ----
        List<GrowthRecord> records = recordMapper.selectList(new LambdaQueryWrapper<GrowthRecord>()
                .eq(GrowthRecord::getUserId, uid)
                .orderByAsc(GrowthRecord::getRecordDate));
        Map<Long, List<String>> recordTagNames = new HashMap<>();
        List<Long> recordIds = records.stream().map(GrowthRecord::getId).collect(Collectors.toList());
        if (!recordIds.isEmpty()) {
            for (RecordTag relation : recordTagMapper.selectList(new LambdaQueryWrapper<RecordTag>()
                    .in(RecordTag::getRecordId, recordIds))) {
                String name = tagNameIndex.get(relation.getTagId());
                if (name != null) {
                    recordTagNames.computeIfAbsent(relation.getRecordId(), k -> new ArrayList<>()).add(name);
                }
            }
        }
        for (GrowthRecord record : records) {
            RecordItem item = new RecordItem();
            item.content = record.getContent();
            item.mood = record.getMood();
            item.growthValue = record.getGrowthValue();
            item.recordDate = record.getRecordDate() == null ? null : record.getRecordDate().toString();
            item.tags = recordTagNames.getOrDefault(record.getId(), new ArrayList<>());
            backup.records.add(item);
        }

        // ---- 笔记本 + 笔记 ----
        Map<Long, String> bookNameIndex = new HashMap<>();
        for (NoteBook book : noteBookMapper.selectList(new LambdaQueryWrapper<NoteBook>().eq(NoteBook::getUserId, uid))) {
            bookNameIndex.put(book.getId(), book.getName());
        }
        List<Note> notes = noteMapper.selectList(new LambdaQueryWrapper<Note>().eq(Note::getUserId, uid));
        Map<Long, List<String>> noteTagNames = new HashMap<>();
        List<Long> noteIds = notes.stream().map(Note::getId).collect(Collectors.toList());
        if (!noteIds.isEmpty()) {
            for (NoteTag relation : noteTagMapper.selectList(new LambdaQueryWrapper<NoteTag>()
                    .in(NoteTag::getNoteId, noteIds))) {
                String name = tagNameIndex.get(relation.getTagId());
                if (name != null) {
                    noteTagNames.computeIfAbsent(relation.getNoteId(), k -> new ArrayList<>()).add(name);
                }
            }
        }
        for (Note note : notes) {
            NoteItem item = new NoteItem();
            item.title = note.getTitle();
            item.content = note.getContent();
            item.status = note.getStatus();
            item.pinned = note.getPinned();
            item.notebookName = note.getNotebookId() == null ? null : bookNameIndex.get(note.getNotebookId());
            item.tags = noteTagNames.getOrDefault(note.getId(), new ArrayList<>());
            backup.notes.add(item);
        }

        // ---- 目标 + 里程碑 ----
        Map<Long, String> goalNameIndex = new HashMap<>();
        for (Goal goal : goalMapper.selectList(new LambdaQueryWrapper<Goal>().eq(Goal::getUserId, uid))) {
            goalNameIndex.put(goal.getId(), goal.getName());
            GoalItem item = new GoalItem();
            item.name = goal.getName();
            item.description = goal.getDescription();
            item.themeColor = goal.getThemeColor();
            item.deadline = goal.getDeadline() == null ? null : goal.getDeadline().toString();
            item.status = goal.getStatus();
            for (Milestone milestone : milestoneMapper.selectList(new LambdaQueryWrapper<Milestone>()
                    .eq(Milestone::getGoalId, goal.getId()))) {
                MilestoneItem msItem = new MilestoneItem();
                msItem.name = milestone.getName();
                msItem.planDate = milestone.getPlanDate() == null ? null : milestone.getPlanDate().toString();
                msItem.done = milestone.getDone();
                item.milestones.add(msItem);
            }
            backup.goals.add(item);
        }

        // ---- 待办 ----
        List<Todo> todos = todoMapper.selectList(new LambdaQueryWrapper<Todo>().eq(Todo::getUserId, uid));
        Map<Long, List<String>> todoTagNames = new HashMap<>();
        List<Long> todoIds = todos.stream().map(Todo::getId).collect(Collectors.toList());
        if (!todoIds.isEmpty()) {
            for (TodoTag relation : todoTagMapper.selectList(new LambdaQueryWrapper<TodoTag>()
                    .in(TodoTag::getTodoId, todoIds))) {
                String name = tagNameIndex.get(relation.getTagId());
                if (name != null) {
                    todoTagNames.computeIfAbsent(relation.getTodoId(), k -> new ArrayList<>()).add(name);
                }
            }
        }
        for (Todo todo : todos) {
            TodoItem item = new TodoItem();
            item.title = todo.getTitle();
            item.description = todo.getDescription();
            item.priority = todo.getPriority();
            item.deadline = todo.getDeadline() == null ? null : todo.getDeadline().format(DATE_TIME_FMT);
            item.remindMinutes = todo.getRemindMinutes();
            item.done = todo.getDone();
            item.goalName = todo.getGoalId() == null ? null : goalNameIndex.get(todo.getGoalId());
            item.tags = todoTagNames.getOrDefault(todo.getId(), new ArrayList<>());
            backup.todos.add(item);
        }

        return backup;
    }

    /**
     * 覆盖式恢复。先把当前用户的数据清掉，再按备份重建。
     * 调用前前端必须弹二次确认，不然太容易误操作。
     */
    @Transactional
    public void importData(BackupVO backup) {
        if (backup == null) {
            throw new BizException(ErrorCode.BACKUP_FORMAT_ERROR);
        }
        Long uid = SecurityUtils.userId();
        clearAll(uid);

        Map<String, Long> tagIdByName = new HashMap<>();
        for (TagItem item : safe(backup.tags)) {
            if (!StringUtils.hasText(item.name)) {
                continue;
            }
            tagIdByName.put(item.name.trim(), createTag(uid, item.name.trim(), item.color));
        }

        // 目标先建，待办要按目标名字挂回去
        Map<String, Long> goalIdByName = new HashMap<>();
        for (GoalItem item : safe(backup.goals)) {
            if (!StringUtils.hasText(item.name)) {
                continue;
            }
            Goal goal = new Goal();
            goal.setUserId(uid);
            goal.setName(item.name.trim());
            goal.setDescription(item.description);
            goal.setThemeColor(StringUtils.hasText(item.themeColor) ? item.themeColor : "#5B8C7B");
            LocalDate deadline = parseDate(item.deadline);
            goal.setDeadline(deadline == null ? LocalDate.now().plusMonths(1) : deadline);
            goal.setStatus(StringUtils.hasText(item.status) ? item.status : "doing");
            goal.setDeleted(0);
            goalMapper.insert(goal);
            goalIdByName.put(goal.getName(), goal.getId());

            int sort = 1;
            for (MilestoneItem ms : safe(item.milestones)) {
                if (!StringUtils.hasText(ms.name)) {
                    continue;
                }
                Milestone milestone = new Milestone();
                milestone.setGoalId(goal.getId());
                milestone.setUserId(uid);
                milestone.setName(ms.name.trim());
                milestone.setPlanDate(parseDate(ms.planDate));
                milestone.setDone(ms.done == null ? 0 : ms.done);
                milestone.setSortNo(sort++);
                milestoneMapper.insert(milestone);
            }
        }

        for (TodoItem item : safe(backup.todos)) {
            if (!StringUtils.hasText(item.title)) {
                continue;
            }
            Todo todo = new Todo();
            todo.setUserId(uid);
            todo.setTitle(item.title.trim());
            todo.setDescription(item.description);
            todo.setPriority(StringUtils.hasText(item.priority) ? item.priority : "medium");
            todo.setDeadline(parseDateTime(item.deadline));
            todo.setRemindMinutes(item.remindMinutes == null ? 30 : item.remindMinutes);
            todo.setDone(item.done == null ? 0 : item.done);
            todo.setGoalId(item.goalName == null ? null : goalIdByName.get(item.goalName));
            todo.setDeleted(0);
            todoMapper.insert(todo);
            for (String tagName : safe(item.tags)) {
                Long tagId = ensureTag(uid, tagIdByName, tagName);
                if (tagId != null) {
                    todoTagMapper.insert(new TodoTag(todo.getId(), tagId));
                }
            }
        }

        for (RecordItem item : safe(backup.records)) {
            if (!StringUtils.hasText(item.content)) {
                continue;
            }
            GrowthRecord record = new GrowthRecord();
            record.setUserId(uid);
            record.setContent(item.content);
            record.setMood(item.mood == null ? 0 : item.mood);
            record.setGrowthValue(item.growthValue == null ? 0 : item.growthValue);
            LocalDate recordDate = parseDate(item.recordDate);
            record.setRecordDate(recordDate == null ? LocalDate.now() : recordDate);
            record.setDeleted(0);
            recordMapper.insert(record);
            for (String tagName : safe(item.tags)) {
                Long tagId = ensureTag(uid, tagIdByName, tagName);
                if (tagId != null) {
                    recordTagMapper.insert(new RecordTag(record.getId(), tagId));
                }
            }
        }

        Map<String, Long> bookIdByName = new HashMap<>();
        for (NoteItem item : safe(backup.notes)) {
            if (!StringUtils.hasText(item.title)) {
                continue;
            }
            Note note = new Note();
            note.setUserId(uid);
            note.setTitle(item.title.trim());
            note.setContent(item.content);
            note.setStatus(StringUtils.hasText(item.status) ? item.status : "draft");
            note.setPinned(item.pinned == null ? 0 : item.pinned);
            if (StringUtils.hasText(item.notebookName)) {
                note.setNotebookId(ensureNotebook(uid, bookIdByName, item.notebookName.trim()));
            }
            note.setDeleted(0);
            noteMapper.insert(note);
            for (String tagName : safe(item.tags)) {
                Long tagId = ensureTag(uid, tagIdByName, tagName);
                if (tagId != null) {
                    noteTagMapper.insert(new NoteTag(note.getId(), tagId));
                }
            }
        }

        // 累计成长值直接按备份里的还原，别自己重算——笔记/待办贡献的成长值没有单独记账
        SysUser user = userMapper.selectById(uid);
        if (user != null) {
            user.setTotalGrowth(backup.totalGrowth == null ? 0 : backup.totalGrowth);
            userMapper.updateById(user);
        }
    }

    /**
     * 全部笔记导出成 markdown 文本，用户拿去别的地方也能看。
     */
    public String exportMarkdown() {
        Long uid = SecurityUtils.userId();
        List<Note> notes = noteMapper.selectList(new LambdaQueryWrapper<Note>()
                .eq(Note::getUserId, uid)
                .orderByAsc(Note::getId));
        StringBuilder sb = new StringBuilder();
        sb.append("# 迹忆笔记导出\n\n");
        for (Note note : notes) {
            sb.append("## ").append(note.getTitle()).append("\n\n");
            sb.append(note.getContent() == null ? "" : note.getContent()).append("\n\n");
            sb.append("---\n\n");
        }
        return sb.toString();
    }

    @Transactional
    public void clearAllData() {
        clearAll(SecurityUtils.userId());
        SysUser user = userMapper.selectById(SecurityUtils.userId());
        if (user != null) {
            user.setTotalGrowth(0);
            userMapper.updateById(user);
        }
    }

    /**
     * 清数据。关联表物理删，业务表走逻辑删除。
     */
    private void clearAll(Long uid) {
        List<Long> recordIds = recordMapper.selectList(new LambdaQueryWrapper<GrowthRecord>()
                        .eq(GrowthRecord::getUserId, uid))
                .stream().map(GrowthRecord::getId).collect(Collectors.toList());
        if (!recordIds.isEmpty()) {
            recordTagMapper.delete(new LambdaQueryWrapper<RecordTag>().in(RecordTag::getRecordId, recordIds));
        }

        List<Long> noteIds = noteMapper.selectList(new LambdaQueryWrapper<Note>().eq(Note::getUserId, uid))
                .stream().map(Note::getId).collect(Collectors.toList());
        if (!noteIds.isEmpty()) {
            noteTagMapper.delete(new LambdaQueryWrapper<NoteTag>().in(NoteTag::getNoteId, noteIds));
        }

        List<Long> todoIds = todoMapper.selectList(new LambdaQueryWrapper<Todo>().eq(Todo::getUserId, uid))
                .stream().map(Todo::getId).collect(Collectors.toList());
        if (!todoIds.isEmpty()) {
            todoTagMapper.delete(new LambdaQueryWrapper<TodoTag>().in(TodoTag::getTodoId, todoIds));
        }

        milestoneMapper.delete(new LambdaQueryWrapper<Milestone>().eq(Milestone::getUserId, uid));
        todoMapper.delete(new LambdaQueryWrapper<Todo>().eq(Todo::getUserId, uid));
        noteMapper.delete(new LambdaQueryWrapper<Note>().eq(Note::getUserId, uid));
        noteBookMapper.delete(new LambdaQueryWrapper<NoteBook>().eq(NoteBook::getUserId, uid));
        goalMapper.delete(new LambdaQueryWrapper<Goal>().eq(Goal::getUserId, uid));
        // 记录之前漏了这一行，清完数据统计里还留着记录数
        recordMapper.delete(new LambdaQueryWrapper<GrowthRecord>().eq(GrowthRecord::getUserId, uid));
        // 标签物理删，逻辑删除会和唯一索引打架，导入重建同名标签时直接 500
        tagMapper.hardDeleteByUser(uid);
        userBadgeMapper.delete(new LambdaQueryWrapper<com.jiyi.entity.UserBadge>()
                .eq(com.jiyi.entity.UserBadge::getUserId, uid));
    }

    private Long createTag(Long uid, String name, String color) {
        Tag tag = new Tag();
        tag.setUserId(uid);
        tag.setName(name);
        tag.setColor(StringUtils.hasText(color) ? color : "#5B8C7B");
        tag.setDeleted(0);
        tagMapper.insert(tag);
        return tag.getId();
    }

    /**
     * 导入时遇到备份里没定义的标签，顺手建一个，不然关联会丢。
     */
    private Long ensureTag(Long uid, Map<String, Long> tagIdByName, String name) {
        if (!StringUtils.hasText(name)) {
            return null;
        }
        String key = name.trim();
        Long existing = tagIdByName.get(key);
        if (existing != null) {
            return existing;
        }
        Long created = createTag(uid, key, null);
        tagIdByName.put(key, created);
        return created;
    }

    private Long ensureNotebook(Long uid, Map<String, Long> bookIdByName, String name) {
        Long existing = bookIdByName.get(name);
        if (existing != null) {
            return existing;
        }
        NoteBook book = new NoteBook();
        book.setUserId(uid);
        book.setName(name);
        book.setSortNo(0);
        book.setDeleted(0);
        noteBookMapper.insert(book);
        bookIdByName.put(name, book.getId());
        return book.getId();
    }

    private <T> List<T> safe(List<T> list) {
        return list == null ? new ArrayList<>() : list;
    }

    private LocalDate parseDate(String text) {
        if (!StringUtils.hasText(text)) {
            return null;
        }
        try {
            return LocalDate.parse(text.trim());
        } catch (Exception e) {
            return null;
        }
    }

    private LocalDateTime parseDateTime(String text) {
        if (!StringUtils.hasText(text)) {
            return null;
        }
        String value = text.trim();
        try {
            return LocalDateTime.parse(value, DATE_TIME_FMT);
        } catch (Exception ignored) {
            // 兼容一下 iso 那种带 T 的写法，用户可能手改过备份文件
        }
        try {
            return LocalDateTime.parse(value);
        } catch (Exception e) {
            return null;
        }
    }
}
