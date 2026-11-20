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
import com.jiyi.entity.GrowthRecord;
import com.jiyi.entity.RecordTag;
import com.jiyi.entity.SysUser;
import com.jiyi.entity.Tag;
import com.jiyi.mapper.GrowthRecordMapper;
import com.jiyi.mapper.NoteBookMapper;
import com.jiyi.mapper.NoteMapper;
import com.jiyi.mapper.NoteTagMapper;
import com.jiyi.mapper.RecordTagMapper;
import com.jiyi.mapper.SysUserMapper;
import com.jiyi.mapper.TagMapper;
import com.jiyi.modules.note.dto.NoteQuery;
import com.jiyi.modules.note.dto.NoteRequest;
import com.jiyi.modules.note.dto.NoteVO;
import com.jiyi.modules.note.dto.PublishRequest;
import com.jiyi.modules.tag.dto.TagVO;
import com.jiyi.security.SecurityUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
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
    private final GrowthRecordMapper recordMapper;
    private final RecordTagMapper recordTagMapper;
    private final SysUserMapper userMapper;

    public NoteService(NoteMapper noteMapper, NoteBookMapper noteBookMapper,
                       NoteTagMapper noteTagMapper, TagMapper tagMapper,
                       GrowthRecordMapper recordMapper, RecordTagMapper recordTagMapper,
                       SysUserMapper userMapper) {
        this.noteMapper = noteMapper;
        this.noteBookMapper = noteBookMapper;
        this.noteTagMapper = noteTagMapper;
        this.tagMapper = tagMapper;
        this.recordMapper = recordMapper;
        this.recordTagMapper = recordTagMapper;
        this.userMapper = userMapper;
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

    /**
     * 某一天创建或发布的笔记，时光机用。
     */
    public List<NoteVO> listOnDate(LocalDate date) {
        Long uid = SecurityUtils.userId();
        LocalDateTime start = date.atStartOfDay();
        LocalDateTime end = date.atTime(23, 59, 59);
        List<Note> notes = noteMapper.selectList(new LambdaQueryWrapper<Note>()
                .eq(Note::getUserId, uid)
                .and(w -> w.between(Note::getCreateTime, start, end)
                        .or(sub -> sub.between(Note::getPublishTime, start, end)))
                .orderByDesc(Note::getId));

        Map<Long, List<TagVO>> tagMap = loadTags(notes.stream().map(Note::getId).collect(Collectors.toList()));
        List<NoteVO> result = new ArrayList<>(notes.size());
        for (Note note : notes) {
            result.add(toVO(note, tagMap.get(note.getId())));
        }
        return result;
    }

    /**
     * 某个标签下的笔记，标签聚合页用。
     */
    public List<NoteVO> listByTag(Long tagId, int limit) {
        Long uid = SecurityUtils.userId();
        List<NoteTag> relations = noteTagMapper.selectList(
                new LambdaQueryWrapper<NoteTag>().eq(NoteTag::getTagId, tagId));
        if (relations.isEmpty()) {
            return new ArrayList<>();
        }
        List<Long> ids = relations.stream().map(NoteTag::getNoteId).distinct().collect(Collectors.toList());
        int safeLimit = Math.max(1, Math.min(limit, 50));
        List<Note> notes = noteMapper.selectList(new LambdaQueryWrapper<Note>()
                .eq(Note::getUserId, uid)
                .in(Note::getId, ids)
                .orderByDesc(Note::getUpdateTime)
                .last("LIMIT " + safeLimit));

        Map<Long, List<TagVO>> tagMap = loadTags(notes.stream().map(Note::getId).collect(Collectors.toList()));
        List<NoteVO> result = new ArrayList<>(notes.size());
        for (Note note : notes) {
            result.add(toVO(note, tagMap.get(note.getId())));
        }
        return result;
    }

    /**
     * 发布笔记。
     * 只有从草稿第一次转成发布时才允许同步生成成长记录，
     * 不然编辑一下点一次发布，成长记录会刷出一堆重复的。
     */
    @Transactional
    public Long publish(Long id, PublishRequest request) {
        Note note = requireOwn(id);
        boolean firstPublish = !"published".equals(note.getStatus());
        if (firstPublish) {
            note.setStatus("published");
            note.setPublishTime(LocalDateTime.now());
            noteMapper.updateById(note);
        }

        if (!firstPublish || !Boolean.TRUE.equals(request.getSyncToRecord())) {
            return null;
        }

        int growth = request.getGrowthValue() == null ? 3 : request.getGrowthValue();
        int mood = request.getMood() == null ? 3 : request.getMood();
        // 前端传进来的值还是得收一下，别让越界数据进库
        growth = Math.max(0, Math.min(10, growth));
        mood = Math.max(-5, Math.min(5, mood));

        GrowthRecord record = new GrowthRecord();
        record.setUserId(note.getUserId());
        record.setContent("发布笔记《" + note.getTitle() + "》" + buildExcerpt(note.getContent()));
        record.setMood(mood);
        record.setGrowthValue(growth);
        record.setRecordDate(LocalDate.now());
        record.setDeleted(0);
        recordMapper.insert(record);

        // 笔记上的标签跟着带到记录上，这样按标签聚合的时候两边能串起来
        List<NoteTag> noteTags = noteTagMapper.selectList(
                new LambdaQueryWrapper<NoteTag>().eq(NoteTag::getNoteId, note.getId()));
        for (NoteTag noteTag : noteTags) {
            recordTagMapper.insert(new RecordTag(record.getId(), noteTag.getTagId()));
        }

        SysUser user = userMapper.selectById(note.getUserId());
        if (user != null) {
            int total = (user.getTotalGrowth() == null ? 0 : user.getTotalGrowth()) + growth;
            user.setTotalGrowth(total);
            userMapper.updateById(user);
        }
        return record.getId();
    }

    /**
     * 正文去掉换行截一小段，生成记录的时候带上，不然记录里全是格式符号。
     */
    private String buildExcerpt(String content) {
        if (!StringUtils.hasText(content)) {
            return "";
        }
        String plain = content.replaceAll("\\s+", " ").trim();
        if (plain.length() > 40) {
            return "：" + plain.substring(0, 40) + "...";
        }
        return "：" + plain;
    }

    public Map<Long, List<TagVO>> loadTags(List<Long> noteIds) {        if (noteIds == null || noteIds.isEmpty()) {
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
