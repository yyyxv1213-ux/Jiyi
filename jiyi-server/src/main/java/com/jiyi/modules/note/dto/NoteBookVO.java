package com.jiyi.modules.note.dto;

/**
 * 笔记本展示结构。带上数量，前端列表能直接显示"12 篇"。
 */
public class NoteBookVO {

    private Long id;
    private String name;
    private Integer sortNo;
    private Integer noteCount;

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

    public Integer getSortNo() {
        return sortNo;
    }

    public void setSortNo(Integer sortNo) {
        this.sortNo = sortNo;
    }

    public Integer getNoteCount() {
        return noteCount;
    }

    public void setNoteCount(Integer noteCount) {
        this.noteCount = noteCount;
    }
}
