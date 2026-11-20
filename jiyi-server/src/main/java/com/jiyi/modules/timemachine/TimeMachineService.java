package com.jiyi.modules.timemachine;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.jiyi.entity.Milestone;
import com.jiyi.mapper.MilestoneMapper;
import com.jiyi.modules.note.NoteService;
import com.jiyi.modules.record.RecordService;
import com.jiyi.modules.timemachine.dto.DaySnapshotVO;
import com.jiyi.modules.todo.TodoService;
import com.jiyi.security.SecurityUtils;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 成长时光机。
 *
 * 说穿了就是按日期把四类数据各查一遍拼起来，
 * 但这个东西用户反馈是"最有感觉"的功能——翻到某天，看到那天干了什么，很容易坚持下来。
 */
@Service
public class TimeMachineService {

    private final RecordService recordService;
    private final TodoService todoService;
    private final NoteService noteService;
    private final MilestoneMapper milestoneMapper;

    public TimeMachineService(RecordService recordService, TodoService todoService,
                              NoteService noteService, MilestoneMapper milestoneMapper) {
        this.recordService = recordService;
        this.todoService = todoService;
        this.noteService = noteService;
        this.milestoneMapper = milestoneMapper;
    }

    public DaySnapshotVO day(LocalDate date) {
        LocalDate target = date == null ? LocalDate.now() : date;

        DaySnapshotVO vo = new DaySnapshotVO();
        vo.setDate(target);
        vo.setRecords(recordService.listByDate(target));
        vo.setTodosDone(todoService.listDoneOn(target));
        vo.setNotes(noteService.listOnDate(target));
        vo.setMilestones(loadMilestones(target));

        int growth = 0;
        for (com.jiyi.modules.record.dto.RecordVO record : vo.getRecords()) {
            growth += record.getGrowthValue() == null ? 0 : record.getGrowthValue();
        }
        vo.setGrowthSum(growth);

        boolean empty = vo.getRecords().isEmpty() && vo.getTodosDone().isEmpty()
                && vo.getNotes().isEmpty() && vo.getMilestones().isEmpty();
        vo.setEmpty(empty);
        vo.setSummary(empty
                ? "这一天没有留下什么痕迹，也许是在休息。"
                : buildSummary(vo));
        return vo;
    }

    /**
     * 去年今日。只返回记录，别的不太有意义。
     */
    public List<com.jiyi.modules.record.dto.RecordVO> lastYearToday() {
        LocalDate lastYear = LocalDate.now().minusYears(1);
        return recordService.listByDate(lastYear);
    }

    private List<String> loadMilestones(LocalDate date) {
        LocalDateTime start = LocalDateTime.of(date, LocalTime.MIN);
        LocalDateTime end = LocalDateTime.of(date, LocalTime.MAX);
        List<Milestone> milestones = milestoneMapper.selectList(new LambdaQueryWrapper<Milestone>()
                .eq(Milestone::getUserId, SecurityUtils.userId())
                .eq(Milestone::getDone, 1)
                .ge(Milestone::getDoneTime, start)
                .le(Milestone::getDoneTime, end));
        List<String> names = new ArrayList<>(milestones.size());
        for (Milestone milestone : milestones) {
            names.add(milestone.getName());
        }
        return names;
    }

    private String buildSummary(DaySnapshotVO vo) {
        StringBuilder sb = new StringBuilder("这天你");
        List<String> parts = new ArrayList<>();
        if (!vo.getRecords().isEmpty()) {
            parts.add("写了 " + vo.getRecords().size() + " 条记录");
        }
        if (!vo.getTodosDone().isEmpty()) {
            parts.add("完成 " + vo.getTodosDone().size() + " 条待办");
        }
        if (!vo.getNotes().isEmpty()) {
            parts.add("更新了 " + vo.getNotes().size() + " 篇笔记");
        }
        if (!vo.getMilestones().isEmpty()) {
            parts.add("达成 " + vo.getMilestones().size() + " 个里程碑");
        }
        sb.append(String.join("，", parts));
        sb.append("，成长值 +").append(vo.getGrowthSum()).append("。");
        return sb.toString();
    }
}
