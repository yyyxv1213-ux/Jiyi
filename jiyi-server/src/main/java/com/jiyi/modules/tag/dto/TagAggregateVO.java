package com.jiyi.modules.tag.dto;

import com.jiyi.modules.note.dto.NoteVO;
import com.jiyi.modules.record.dto.RecordVO;
import com.jiyi.modules.todo.dto.TodoVO;

import java.util.ArrayList;
import java.util.List;

/**
 * 标签聚合：这个标签下面挂了哪些记录、笔记、待办。
 */
public class TagAggregateVO {

    private TagVO tag;
    private List<RecordVO> records = new ArrayList<>();
    private List<NoteVO> notes = new ArrayList<>();
    private List<TodoVO> todos = new ArrayList<>();

    public TagVO getTag() {
        return tag;
    }

    public void setTag(TagVO tag) {
        this.tag = tag;
    }

    public List<RecordVO> getRecords() {
        return records;
    }

    public void setRecords(List<RecordVO> records) {
        this.records = records;
    }

    public List<NoteVO> getNotes() {
        return notes;
    }

    public void setNotes(List<NoteVO> notes) {
        this.notes = notes;
    }

    public List<TodoVO> getTodos() {
        return todos;
    }

    public void setTodos(List<TodoVO> todos) {
        this.todos = todos;
    }
}
