package com.jiyi.modules.timemachine.dto;

import com.jiyi.modules.note.dto.NoteVO;
import com.jiyi.modules.record.dto.RecordVO;
import com.jiyi.modules.todo.dto.TodoVO;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * 某一天的全景快照。
 * 时光机就是把这一天的记录、完成的待办、写的笔记、达成的里程碑摊开给用户看。
 */
public class DaySnapshotVO {

    private LocalDate date;
    private List<RecordVO> records = new ArrayList<>();
    private List<TodoVO> todosDone = new ArrayList<>();
    private List<NoteVO> notes = new ArrayList<>();
    private List<String> milestones = new ArrayList<>();
    private int growthSum;
    private boolean empty;
    private String summary;

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public List<RecordVO> getRecords() {
        return records;
    }

    public void setRecords(List<RecordVO> records) {
        this.records = records;
    }

    public List<TodoVO> getTodosDone() {
        return todosDone;
    }

    public void setTodosDone(List<TodoVO> todosDone) {
        this.todosDone = todosDone;
    }

    public List<NoteVO> getNotes() {
        return notes;
    }

    public void setNotes(List<NoteVO> notes) {
        this.notes = notes;
    }

    public List<String> getMilestones() {
        return milestones;
    }

    public void setMilestones(List<String> milestones) {
        this.milestones = milestones;
    }

    public int getGrowthSum() {
        return growthSum;
    }

    public void setGrowthSum(int growthSum) {
        this.growthSum = growthSum;
    }

    public boolean isEmpty() {
        return empty;
    }

    public void setEmpty(boolean empty) {
        this.empty = empty;
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }
}
