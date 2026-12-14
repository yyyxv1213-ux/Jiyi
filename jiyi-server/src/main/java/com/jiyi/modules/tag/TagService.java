package com.jiyi.modules.tag;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.jiyi.common.BizException;
import com.jiyi.common.ErrorCode;
import com.jiyi.entity.NoteTag;
import com.jiyi.entity.RecordTag;
import com.jiyi.entity.Tag;
import com.jiyi.entity.TodoTag;
import com.jiyi.mapper.NoteTagMapper;
import com.jiyi.mapper.RecordTagMapper;
import com.jiyi.mapper.TagMapper;
import com.jiyi.mapper.TodoTagMapper;
import com.jiyi.modules.note.NoteService;
import com.jiyi.modules.record.RecordService;
import com.jiyi.modules.tag.dto.TagAggregateVO;
import com.jiyi.modules.tag.dto.TagCloudItem;
import com.jiyi.modules.tag.dto.TagRequest;
import com.jiyi.modules.tag.dto.TagVO;
import com.jiyi.modules.todo.TodoService;
import com.jiyi.security.SecurityUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * 标签。
 *
 * 标签聚合这块比较绕：记录、笔记、待办三张中间表分别查一遍，
 * 再各自把 VO 拼出来。数据量不大就先这么写，逻辑清楚比省那几次查询重要。
 */
@Service
public class TagService {

    private final TagMapper tagMapper;
    private final RecordTagMapper recordTagMapper;
    private final NoteTagMapper noteTagMapper;
    private final TodoTagMapper todoTagMapper;
    private final RecordService recordService;
    private final NoteService noteService;
    private final TodoService todoService;

    public TagService(TagMapper tagMapper, RecordTagMapper recordTagMapper,
                      NoteTagMapper noteTagMapper, TodoTagMapper todoTagMapper,
                      RecordService recordService, NoteService noteService, TodoService todoService) {
        this.tagMapper = tagMapper;
        this.recordTagMapper = recordTagMapper;
        this.noteTagMapper = noteTagMapper;
        this.todoTagMapper = todoTagMapper;
        this.recordService = recordService;
        this.noteService = noteService;
        this.todoService = todoService;
    }

    public List<TagVO> list() {
        List<Tag> tags = tagMapper.selectList(new LambdaQueryWrapper<Tag>()
                .eq(Tag::getUserId, SecurityUtils.userId())
                .orderByAsc(Tag::getId));
        List<TagVO> result = new ArrayList<>(tags.size());
        for (Tag tag : tags) {
            result.add(new TagVO(tag.getId(), tag.getName(), tag.getColor()));
        }
        return result;
    }

    public List<TagCloudItem> cloud() {
        List<Tag> tags = tagMapper.selectList(new LambdaQueryWrapper<Tag>()
                .eq(Tag::getUserId, SecurityUtils.userId()));

        List<TagCloudItem> result = new ArrayList<>(tags.size());
        for (Tag tag : tags) {
            int count = countUsage(tag.getId());
            TagCloudItem item = new TagCloudItem();
            item.setId(tag.getId());
            item.setName(tag.getName());
            item.setColor(tag.getColor());
            item.setUseCount(count);
            result.add(item);
        }
        // 用得多排前面，标签页一进来就看到最常用的
        result.sort((a, b) -> Integer.compare(b.getUseCount(), a.getUseCount()));
        return result;
    }

    public Long create(TagRequest request) {
        Long uid = SecurityUtils.userId();
        String name = request.getName().trim();
        Long exists = tagMapper.selectCount(new LambdaQueryWrapper<Tag>()
                .eq(Tag::getUserId, uid)
                .eq(Tag::getName, name));
        if (exists != null && exists > 0) {
            throw new BizException(ErrorCode.PARAM_INVALID.getCode(), "这个标签已经有了");
        }
        Tag tag = new Tag();
        tag.setUserId(uid);
        tag.setName(name);
        tag.setColor(request.getColor() == null || request.getColor().isEmpty() ? "#5B8C7B" : request.getColor());
        tag.setDeleted(0);
        tagMapper.insert(tag);
        return tag.getId();
    }

    public void update(Long id, TagRequest request) {
        Tag tag = requireOwn(id);
        tag.setName(request.getName().trim());
        if (request.getColor() != null && !request.getColor().isEmpty()) {
            tag.setColor(request.getColor());
        }
        tagMapper.updateById(tag);
    }

    /**
     * 删标签要连带清掉三张中间表，不然会留下指向不存在标签的脏关联。
     * 标签本身直接物理删除，逻辑删除会占着唯一索引，同名标签就建不回来了。
     */
    @Transactional
    public void delete(Long id) {
        Tag tag = requireOwn(id);
        recordTagMapper.delete(new LambdaQueryWrapper<RecordTag>().eq(RecordTag::getTagId, id));
        noteTagMapper.delete(new LambdaQueryWrapper<NoteTag>().eq(NoteTag::getTagId, id));
        todoTagMapper.delete(new LambdaQueryWrapper<TodoTag>().eq(TodoTag::getTagId, id));
        tagMapper.hardDelete(id, tag.getUserId());
    }

    public TagAggregateVO aggregate(Long tagId, int limit) {
        Tag tag = requireOwn(tagId);
        TagAggregateVO vo = new TagAggregateVO();
        vo.setTag(new TagVO(tag.getId(), tag.getName(), tag.getColor()));
        vo.setRecords(recordService.listByTag(tagId, limit));
        vo.setNotes(noteService.listByTag(tagId, limit));
        vo.setTodos(todoService.listByTag(tagId, limit));
        return vo;
    }

    private int countUsage(Long tagId) {
        Long records = recordTagMapper.selectCount(new LambdaQueryWrapper<RecordTag>().eq(RecordTag::getTagId, tagId));
        Long notes = noteTagMapper.selectCount(new LambdaQueryWrapper<NoteTag>().eq(NoteTag::getTagId, tagId));
        Long todos = todoTagMapper.selectCount(new LambdaQueryWrapper<TodoTag>().eq(TodoTag::getTagId, tagId));
        return (records == null ? 0 : records.intValue())
                + (notes == null ? 0 : notes.intValue())
                + (todos == null ? 0 : todos.intValue());
    }

    private Tag requireOwn(Long id) {
        Tag tag = tagMapper.selectById(id);
        if (tag == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND);
        }
        if (!tag.getUserId().equals(SecurityUtils.userId())) {
            throw new BizException(ErrorCode.FORBIDDEN);
        }
        return tag;
    }
}
