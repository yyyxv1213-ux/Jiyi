package com.jiyi.modules.data.dto;

import java.util.ArrayList;
import java.util.List;

/**
 * 备份文件结构。
 *
 * 这里故意用 public 字段而不是一堆 getter/setter——
 * 它就是个纯粹的数据载体，只在导出和导入之间传一次，
 * 套一层封装没什么意义，Jackson 也认 public 字段。
 *
 * 关联关系全用名字表达（标签名、笔记本名、目标名），
 * 不带自增 id，这样换一个库导入也不会串号。
 */
public class BackupVO {

    public String version = "1.0";
    public String username;
    public String exportedAt;
    public Integer totalGrowth;

    public List<TagItem> tags = new ArrayList<>();
    public List<RecordItem> records = new ArrayList<>();
    public List<NoteItem> notes = new ArrayList<>();
    public List<TodoItem> todos = new ArrayList<>();
    public List<GoalItem> goals = new ArrayList<>();

    public static class TagItem {
        public String name;
        public String color;
    }

    public static class RecordItem {
        public String content;
        public Integer mood;
        public Integer growthValue;
        public String recordDate;
        public List<String> tags = new ArrayList<>();
    }

    public static class NoteItem {
        public String title;
        public String content;
        public String status;
        public Integer pinned;
        public String notebookName;
        public List<String> tags = new ArrayList<>();
    }

    public static class TodoItem {
        public String title;
        public String description;
        public String priority;
        public String deadline;
        public Integer remindMinutes;
        public Integer done;
        public String goalName;
        public List<String> tags = new ArrayList<>();
    }

    public static class GoalItem {
        public String name;
        public String description;
        public String themeColor;
        public String deadline;
        public String status;
        public List<MilestoneItem> milestones = new ArrayList<>();
    }

    public static class MilestoneItem {
        public String name;
        public String planDate;
        public Integer done;
    }
}
