package com.jiyi.modules.note.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import java.util.List;

/**
 * 笔记保存入参。正文是 markdown 原文，后端只存不解析。
 */
public class NoteRequest {

    /** 允许为空，等于放进"未分类" */
    private Long notebookId;

    @NotBlank(message = "标题不能为空")
    @Size(max = 200, message = "标题最多 200 个字")
    private String title;

    @Size(max = 20000, message = "正文太长了，建议拆成几篇")
    private String content;

    private List<Long> tagIds;

    /** 1 置顶，0 普通 */
    private Integer pinned;

    public Long getNotebookId() {
        return notebookId;
    }

    public void setNotebookId(Long notebookId) {
        this.notebookId = notebookId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public List<Long> getTagIds() {
        return tagIds;
    }

    public void setTagIds(List<Long> tagIds) {
        this.tagIds = tagIds;
    }

    public Integer getPinned() {
        return pinned;
    }

    public void setPinned(Integer pinned) {
        this.pinned = pinned;
    }
}
