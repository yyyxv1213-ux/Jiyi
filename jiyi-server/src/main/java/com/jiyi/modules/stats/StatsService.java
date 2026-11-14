package com.jiyi.modules.stats;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.jiyi.entity.GrowthRecord;
import com.jiyi.entity.Note;
import com.jiyi.entity.SysUser;
import com.jiyi.entity.Todo;
import com.jiyi.mapper.GrowthRecordMapper;
import com.jiyi.mapper.NoteMapper;
import com.jiyi.mapper.SysUserMapper;
import com.jiyi.mapper.TodoMapper;
import com.jiyi.modules.achievement.AchievementService;
import com.jiyi.modules.stats.dto.EmotionPoint;
import com.jiyi.modules.stats.dto.OverviewVO;
import com.jiyi.modules.stats.dto.ReviewReportVO;
import com.jiyi.modules.stats.dto.SourceShare;
import com.jiyi.security.SecurityUtils;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 统计和复盘。
 * 这里全是读操作，没加事务，查询之间数据差一点点不影响看。
 */
@Service
public class StatsService {

    private final SysUserMapper userMapper;
    private final GrowthRecordMapper recordMapper;
    private final NoteMapper noteMapper;
    private final TodoMapper todoMapper;
    private final AchievementService achievementService;

    public StatsService(SysUserMapper userMapper, GrowthRecordMapper recordMapper,
                        NoteMapper noteMapper, TodoMapper todoMapper,
                        AchievementService achievementService) {
        this.userMapper = userMapper;
        this.recordMapper = recordMapper;
        this.noteMapper = noteMapper;
        this.todoMapper = todoMapper;
        this.achievementService = achievementService;
    }

    public OverviewVO overview() {
        Long uid = SecurityUtils.userId();
        OverviewVO vo = new OverviewVO();

        SysUser user = userMapper.selectById(uid);
        vo.setTotalGrowth(user == null || user.getTotalGrowth() == null ? 0 : user.getTotalGrowth());

        Long records = recordMapper.selectCount(new LambdaQueryWrapper<GrowthRecord>().eq(GrowthRecord::getUserId, uid));
        vo.setRecordCount(records == null ? 0 : records.intValue());

        Long notes = noteMapper.selectCount(new LambdaQueryWrapper<Note>().eq(Note::getUserId, uid));
        vo.setNoteCount(notes == null ? 0 : notes.intValue());

        Long todoTotal = todoMapper.selectCount(new LambdaQueryWrapper<Todo>().eq(Todo::getUserId, uid));
        Long todoDone = todoMapper.selectCount(new LambdaQueryWrapper<Todo>()
                .eq(Todo::getUserId, uid).eq(Todo::getDone, 1));
        int total = todoTotal == null ? 0 : todoTotal.intValue();
        int done = todoDone == null ? 0 : todoDone.intValue();
        vo.setTodoTotal(total);
        vo.setTodoDone(done);
        vo.setTodoRate(total == 0 ? 0 : (int) Math.round(done * 100.0 / total));

        vo.setStreakDays(achievementService.streakDays(uid));
        // 顺手结算一次徽章，不然总览上的数量要等用户点进徽章墙才更新
        achievementService.refreshAndList();
        vo.setBadgeCount(achievementService.countOwned(uid));
        return vo;
    }

    /**
     * 近 N 天的情绪曲线。
     */
    public List<EmotionPoint> emotionTrend(int days) {
        Long uid = SecurityUtils.userId();
        int span = days <= 0 ? 30 : days;
        LocalDate end = LocalDate.now();
        LocalDate start = end.minusDays(span - 1);

        List<GrowthRecord> records = recordMapper.selectList(new LambdaQueryWrapper<GrowthRecord>()
                .eq(GrowthRecord::getUserId, uid)
                .ge(GrowthRecord::getRecordDate, start)
                .le(GrowthRecord::getRecordDate, end));

        Map<LocalDate, int[]> agg = new HashMap<>();
        for (GrowthRecord record : records) {
            int[] slot = agg.computeIfAbsent(record.getRecordDate(), k -> new int[]{0, 0});
            slot[0] += record.getMood() == null ? 0 : record.getMood();
            slot[1] += 1;
        }

        List<EmotionPoint> points = new ArrayList<>(span);
        LocalDate cursor = start;
        while (!cursor.isAfter(end)) {
            int[] slot = agg.get(cursor);
            if (slot == null || slot[1] == 0) {
                points.add(new EmotionPoint(cursor, null));
            } else {
                points.add(new EmotionPoint(cursor, Math.round(slot[0] * 10.0 / slot[1]) / 10.0));
            }
            cursor = cursor.plusDays(1);
        }
        return points;
    }

    /**
     * 成长来源分布，按行为次数算占比。
     */
    public List<SourceShare> growthSource() {
        Long uid = SecurityUtils.userId();
        Long recordCount = recordMapper.selectCount(new LambdaQueryWrapper<GrowthRecord>().eq(GrowthRecord::getUserId, uid));
        Long doneTodo = todoMapper.selectCount(new LambdaQueryWrapper<Todo>()
                .eq(Todo::getUserId, uid).eq(Todo::getDone, 1));
        Long publishedNote = noteMapper.selectCount(new LambdaQueryWrapper<Note>()
                .eq(Note::getUserId, uid).eq(Note::getStatus, "published"));

        int records = recordCount == null ? 0 : recordCount.intValue();
        int todos = doneTodo == null ? 0 : doneTodo.intValue();
        int notes = publishedNote == null ? 0 : publishedNote.intValue();
        int sum = records + todos + notes;

        List<SourceShare> list = new ArrayList<>(3);
        list.add(new SourceShare("record", records, percent(records, sum)));
        list.add(new SourceShare("todo", todos, percent(todos, sum)));
        list.add(new SourceShare("note", notes, percent(notes, sum)));
        return list;
    }

    /**
     * 复盘报告。period 传 week 或 month，别的值一律按 week 处理。
     */
    public ReviewReportVO report(String period) {
        Long uid = SecurityUtils.userId();
        boolean week = !"month".equalsIgnoreCase(period);

        LocalDate end = LocalDate.now();
        LocalDate start = week ? end.minusDays(6) : end.withDayOfMonth(1);
        LocalDateTime startTime = LocalDateTime.of(start, LocalTime.MIN);

        ReviewReportVO vo = new ReviewReportVO();
        vo.setPeriod(week ? "week" : "month");
        vo.setStartDate(start);
        vo.setEndDate(end);

        List<GrowthRecord> records = recordMapper.selectList(new LambdaQueryWrapper<GrowthRecord>()
                .eq(GrowthRecord::getUserId, uid)
                .ge(GrowthRecord::getRecordDate, start)
                .le(GrowthRecord::getRecordDate, end));

        int growth = 0;
        int moodSum = 0;
        int moodCount = 0;
        for (GrowthRecord record : records) {
            growth += record.getGrowthValue() == null ? 0 : record.getGrowthValue();
            if (record.getMood() != null) {
                moodSum += record.getMood();
                moodCount++;
            }
        }
        vo.setRecordCount(records.size());
        vo.setGrowthAdded(growth);
        vo.setAvgMood(moodCount == 0 ? null : Math.round(moodSum * 10.0 / moodCount) / 10.0);

        Long todoDone = todoMapper.selectCount(new LambdaQueryWrapper<Todo>()
                .eq(Todo::getUserId, uid)
                .eq(Todo::getDone, 1)
                .ge(Todo::getDoneTime, startTime));
        vo.setTodoDone(todoDone == null ? 0 : todoDone.intValue());

        Long noteCount = noteMapper.selectCount(new LambdaQueryWrapper<Note>()
                .eq(Note::getUserId, uid)
                .eq(Note::getStatus, "published")
                .ge(Note::getPublishTime, startTime));
        vo.setNoteCount(noteCount == null ? 0 : noteCount.intValue());

        vo.setSummary(buildSummary(vo, week));
        vo.setHighlights(buildHighlights(vo));
        return vo;
    }

    private String buildSummary(ReviewReportVO vo, boolean week) {
        String scope = week ? "这一周" : "这个月";
        if (vo.getRecordCount() == 0) {
            return scope + "还没有记录，从今天开始也不晚。";
        }
        StringBuilder sb = new StringBuilder();
        sb.append(scope).append("你写了 ").append(vo.getRecordCount()).append(" 条记录，");
        sb.append("成长值累计涨了 ").append(vo.getGrowthAdded()).append(" 点。");
        if (vo.getTodoDone() > 0) {
            sb.append("顺手完成了 ").append(vo.getTodoDone()).append(" 条待办，");
        }
        if (vo.getNoteCount() > 0) {
            sb.append("还发布了 ").append(vo.getNoteCount()).append(" 篇笔记，");
        }
        if (vo.getAvgMood() != null) {
            double mood = vo.getAvgMood();
            if (mood >= 3) {
                sb.append("整体状态挺积极的。");
            } else if (mood >= 0) {
                sb.append("状态还算平稳。");
            } else {
                sb.append("有几天情绪偏低，别太逼自己。");
            }
        }
        return sb.toString();
    }

    private List<String> buildHighlights(ReviewReportVO vo) {
        List<String> highlights = new ArrayList<>();
        if (vo.getRecordCount() >= 5) {
            highlights.add("记录频率挺稳定，保持这个节奏");
        }
        if (vo.getTodoDone() > 0) {
            highlights.add("完成了 " + vo.getTodoDone() + " 条待办，进度在往前走");
        }
        if (vo.getGrowthAdded() >= 30) {
            highlights.add("成长值涨得不错，说明这段时间没白过");
        }
        if (vo.getAvgMood() != null && vo.getAvgMood() < 0) {
            highlights.add("情绪偏低的时候可以少安排一点，缓缓再说");
        }
        if (highlights.isEmpty()) {
            highlights.add("数据还不多，多记几天就有东西看了");
        }
        return highlights;
    }

    private int percent(int part, int total) {
        if (total <= 0) {
            return 0;
        }
        return (int) Math.round(part * 100.0 / total);
    }
}
