package com.jiyi.modules.note;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jiyi.common.BizException;
import com.jiyi.common.ErrorCode;
import com.jiyi.common.PageResult;
import com.jiyi.entity.Note;
import com.jiyi.entity.NoteBook;
import com.jiyi.entity.NoteTag;
import com.jiyi.entity.Tag;
import com.jiyi.mapper.NoteBookMapper;
import com.jiyi.mapper.NoteMapper;
import com.jiyi.mapper.NoteTagMapper;
import com.jiyi.mapper.TagMapper;
import com.jiyi.modules.note.dto.NoteQuery;
import com.jiyi.modules.note.dto.NoteRequest;
import com.jiyi.modules.note.dto.NoteVO;
import com.jiyi.modules.tag.dto.TagVO;
import com.jiyi.security.SecurityUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 笔记。
 * 正文按 markdown 原样存，渲染交给前端。
 */
@Service
public class NoteService {

    private final NoteMapper noteMapper;
    private final NoteBookMapper noteBookMapper;
    private final NoteTagMapper noteTagMapper;
    private final TagMapper tagMapper;

    public NoteService(NoteMapper noteMapper, NoteBookMapper noteBookMapper,
                       NoteTagMapper noteTagMapper, TagMapper tagMapper) {
        this.noteMapper = noteMapper;
        this.noteBookMapper = noteBookMapper;
        this.noteTagMapper = noteTagMapper;
        this.tagMapper = tagMapper;
    }

    public PageResult<NoteVO> page(NoteQuery query) {
        Long uid = SecurityUtils.userId();

        LambdaQueryWrapper<Note> wrapper = new LambdaQueryWrapper<Note>()
                .eq(Note::getUserId, uid)
                .eq(query.getNotebookId() != null, Note::getNotebookId, query.getNotebookId())
                .eq(StringUtils.hasText(query.getStatus()), Note::getStatus, query.getStatus());

        if (StringUtils.hasText(query.getKeyword())) {
            String keyword = query.getKeyword().trim();
            // 标题和正文都搜，用户不一定记得关键词出现在哪
            wrapper.and(w -> w.like(Note::getTitle, keyword).or().like(Note::getContent, keyword));
        }
        // 置顶的排前面，剩下的按更新时间倒序
        wrapper.orderByDesc(Note::getPinned).orderByDesc(Note::getUpdateTime);

        IPage<Note> page = noteMapper.selectPage(new Page<>(query.getCurrent(), query.getSize()), wrapper);
        List<Long> ids = page.getRecords().stream().map(Note::getId).collect(Collectors.toList());
        Map<Long, List<TagVO>> tagMap = loadTags(ids);

        // 笔记本名字一起带出来，前端就不用再请求一次
        Map<Long, String> bookNames = new HashMap<>();
        Set<Long> bookIds = page.getRecords().stream()
                .map(Note::getNotebookId).filter(java.util.Objects::nonNull).collect(Collectors.toSet());
        if (!bookIds.isEmpty()) {
            for (NoteBook book : noteBookMapper.selectBatchIds(bookIds)) {
                bookNames.put(book.getId(), book.getName());
            }
        }

        List<NoteVO> voList = new ArrayList<>();
        for (Note note : page.getRecords()) {
            NoteVO vo = toVO(note, tagMap.get(note.getId()));
            vo.setNotebookName(note.getNotebookId() == null ? null : bookNames.get(note.getNotebookId()));
            voList.add(vo);
        }
        return PageResult.of(page, voList);
    }

    public NoteVO detail(Long id) {
        Note note = requireOwn(id);
        Map<Long, List<TagVO>> tagMap = loadTags(Collections.singletonList(id));
        NoteVO vo = toVO(note, tagMap.get(id));
        if (note.getNotebookId() != null) {
            NoteBook book = noteBookMapper.selectById(note.getNotebookId());
            vo.setNotebookName(book == null ? null : book.getName());
        }
        return vo;
    }

    @Transactional
    public Long create(NoteRequest request) {
        Long uid = SecurityUtils.userId();
        Note note = new Note();
        note.setUserId(uid);
        note.setNotebookId(request.getNotebookId());
        note.setTitle(request.getTitle().trim());
        note.setContent(request.getContent());
        note.setStatus("draft");
        note.setPinned(request.getPinned() == null ? 0 : request.getPinned());
        note.setDeleted(0);
        noteMapper.insert(note);

        saveNoteTags(note.getId(), uid, request.getTagIds());
        return note.getId();
    }

    @Transactional
    public void update(Long id, NoteRequest request) {
        Note note = requireOwn(id);
        note.setNotebookId(request.getNotebookId());
        note.setTitle(request.getTitle().trim());
        note.setContent(request.getContent());
        if (request.getPinned() != null) {
            note.setPinned(request.getPinned());
        }
        noteMapper.updateById(note);

        clearNoteTags(id);
        saveNoteTags(id, note.getUserId(), request.getTagIds());
    }

    @Transactional
    public void delete(Long id) {
        requireOwn(id);
        clearNoteTags(id);
        noteMapper.deleteById(id);
    }

    /**
     * 置顶/取消置顶单独开个接口，列表上直接点一下就行，不用进编辑页。
     */
    public void togglePin(Long id, Integer pinned) {
        Note note = requireOwn(id);
        note.setPinned(pinned == null || pinned == 0 ? 0 : 1);
        noteMapper.updateById(note);
    }

    public Map<Long, List<TagVO>> loadTags(List<Long> noteIds) {
        if (noteIds == null || noteIds.isEmpty()) {
            return Collections.emptyMap();
        }
        List<NoteTag> relations = noteTagMapper.selectList(
                new LambdaQueryWrapper<NoteTag>().in(NoteTag::getNoteId, noteIds));
        if (relations.isEmpty()) {
            return Collections.emptyMap();
        }
        Set<Long> tagIds = relations.stream().map(NoteTag::getTagId).collect(Collectors.toSet());
        Map<Long, Tag> tagIndex = new HashMap<>();
        for (Tag tag : tagMapper.selectBatchIds(tagIds)) {
            tagIndex.put(tag.getId(), tag);
        }

        Map<Long, List<TagVO>> result = new HashMap<>();
        for (NoteTag relation : relations) {
            Tag tag = tagIndex.get(relation.getTagId());
            if (tag == null) {
                continue;
            }
            result.computeIfAbsent(relation.getNoteId(), k -> new ArrayList<>())
                    .add(new TagVO(tag.getId(), tag.getName(), tag.getColor()));
        }
        return result;
    }

    private void saveNoteTags(Long noteId, Long uid, List<Long> tagIds) {
        if (tagIds == null || tagIds.isEmpty()) {
            return;
        }
        List<Tag> ownTags = tagMapper.selectList(new LambdaQueryWrapper<Tag>()
                .eq(Tag::getUserId, uid)
                .in(Tag::getId, new ArrayList<>(new HashSet<>(tagIds))));
        for (Tag tag : ownTags) {
            noteTagMapper.insert(new NoteTag(noteId, tag.getId()));
        }
    }

    private void clearNoteTags(Long noteId) {
        noteTagMapper.delete(new LambdaQueryWrapper<NoteTag>().eq(NoteTag::getNoteId, noteId));
    }

    private Note requireOwn(Long id) {
        Note note = noteMapper.selectById(id);
        if (note == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND);
        }
        if (!note.getUserId().equals(SecurityUtils.userId())) {
            throw new BizException(ErrorCode.FORBIDDEN);
        }
        return note;
    }

    private NoteVO toVO(Note note, List<TagVO> tags) {
        NoteVO vo = new NoteVO();
        vo.setId(note.getId());
        vo.setNotebookId(note.getNotebookId());
        vo.setTitle(note.getTitle());
        vo.setContent(note.getContent());
        vo.setStatus(note.getStatus());
        vo.setPinned(note.getPinned());
        vo.setPublishTime(note.getPublishTime());
        vo.setCreateTime(note.getCreateTime());
        vo.setUpdateTime(note.getUpdateTime());
        vo.setTags(tags == null ? new ArrayList<>() : tags);
        return vo;
    }
}
