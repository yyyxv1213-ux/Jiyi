package com.jiyi.config;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.jiyi.entity.Goal;
import com.jiyi.entity.GrowthRecord;
import com.jiyi.entity.Milestone;
import com.jiyi.entity.Note;
import com.jiyi.entity.NoteBook;
import com.jiyi.entity.RecordTag;
import com.jiyi.entity.SysUser;
import com.jiyi.entity.Tag;
import com.jiyi.entity.Todo;
import com.jiyi.mapper.GoalMapper;
import com.jiyi.mapper.GrowthRecordMapper;
import com.jiyi.mapper.MilestoneMapper;
import com.jiyi.mapper.NoteBookMapper;
import com.jiyi.mapper.NoteMapper;
import com.jiyi.mapper.RecordTagMapper;
import com.jiyi.mapper.SysUserMapper;
import com.jiyi.mapper.TagMapper;
import com.jiyi.mapper.TodoMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * 演示数据初始化。
 * h2 每次重启都是空库，不塞点数据前端打开一片空白没法看，所以启动时补一份。
 * 已经有 demo 账号就直接跳过，不会重复插。
 */
@Component
@org.springframework.context.annotation.Profile("!test")
public class DataInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private static final String DEMO_USERNAME = "demo";

    private final SysUserMapper userMapper;
    private final TagMapper tagMapper;
    private final GrowthRecordMapper recordMapper;
    private final RecordTagMapper recordTagMapper;
    private final NoteBookMapper noteBookMapper;
    private final NoteMapper noteMapper;
    private final GoalMapper goalMapper;
    private final MilestoneMapper milestoneMapper;
    private final TodoMapper todoMapper;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(SysUserMapper userMapper, TagMapper tagMapper, GrowthRecordMapper recordMapper,
                           RecordTagMapper recordTagMapper, NoteBookMapper noteBookMapper, NoteMapper noteMapper,
                           GoalMapper goalMapper, MilestoneMapper milestoneMapper, TodoMapper todoMapper,
                           PasswordEncoder passwordEncoder) {
        this.userMapper = userMapper;
        this.tagMapper = tagMapper;
        this.recordMapper = recordMapper;
        this.recordTagMapper = recordTagMapper;
        this.noteBookMapper = noteBookMapper;
        this.noteMapper = noteMapper;
        this.goalMapper = goalMapper;
        this.milestoneMapper = milestoneMapper;
        this.todoMapper = todoMapper;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(ApplicationArguments args) {
        Long existing = userMapper.selectCount(new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, DEMO_USERNAME));
        if (existing != null && existing > 0) {
            return;
        }
        log.info("库里没有演示账号，开始初始化一份示例数据");

        SysUser user = new SysUser();
        user.setUsername(DEMO_USERNAME);
        user.setPassword(passwordEncoder.encode("demo123"));
        user.setNickname("小迹");
        user.setSignature("把每天的小进步攒起来");
        user.setMotto("今年一定要上岸");
        user.setTotalGrowth(0);
        user.setDeleted(0);
        userMapper.insert(user);
        Long uid = user.getId();

        // ---- 标签 ----
        Long tagStudy = createTag(uid, "学习", "#5B8C7B");
        Long tagRead = createTag(uid, "阅读", "#4A7C9B");
        Long tagSport = createTag(uid, "运动", "#C2703F");
        Long tagReview = createTag(uid, "复盘", "#8A6FA8");
        createTag(uid, "生活", "#B08A5A");

        // ---- 成长记录：最近 12 天，留几天空白比较真实 ----
        String[] contents = {
                "早上六点半起了，背了四十分钟单词，效率还不错。",
                "下午做了一套数学真题，错得有点多，晚上把错题过了一遍。",
                "专业课第二章看完，做了思维导图。",
                "跑步三公里，回来洗个澡继续看书。",
                "有点静不下心，只看了半小时书，明天补回来。",
                "把上周的错题重新做了一遍，正确率提上来了。",
                "英语阅读错两题，长难句还是弱项。",
                "整理了一个政治知识点笔记，感觉清爽多了。",
                "状态一般，但好歹读了二十页书。",
                "复习了数据结构线性表部分，代码也敲了一遍。",
                "和室友聊了会天，放松了一下，晚上补了英语。",
                "今天给自己放了个假，看了一部电影。"
        };
        int[] moods = {4, 1, 3, 5, -2, 4, 0, 3, 1, 4, 2, 5};
        int[] values = {6, 7, 8, 5, 2, 9, 4, 6, 3, 8, 5, 2};
        Long[] tagPool = {tagStudy, tagRead, tagSport, tagReview};

        int growthSum = 0;
        LocalDate today = LocalDate.now();
        for (int i = 0; i < contents.length; i++) {
            GrowthRecord record = new GrowthRecord();
            record.setUserId(uid);
            record.setContent(contents[i]);
            record.setMood(moods[i]);
            record.setGrowthValue(values[i]);
            record.setRecordDate(today.minusDays(i));
            record.setDeleted(0);
            recordMapper.insert(record);
            growthSum += values[i];

            // 每条挂一个标签，隔几条多挂一个，标签云看起来才有层次
            // 用 set 去个重，不然主标签正好是复盘的时候会插两条一样的，撞唯一索引
            Set<Long> tagIds = new LinkedHashSet<>();
            tagIds.add(tagPool[i % tagPool.length]);
            if (i % 3 == 0) {
                tagIds.add(tagReview);
            }
            for (Long tagId : tagIds) {
                recordTagMapper.insert(new RecordTag(record.getId(), tagId));
            }
        }

        // ---- 笔记 ----
        NoteBook book = new NoteBook();
        book.setUserId(uid);
        book.setName("备考随记");
        book.setSortNo(1);
        book.setDeleted(0);
        noteBookMapper.insert(book);

        Note note1 = new Note();
        note1.setUserId(uid);
        note1.setNotebookId(book.getId());
        note1.setTitle("数学复习节奏");
        note1.setContent("# 数学复习节奏\n\n## 现阶段\n\n- 每天一套真题，限时 2 小时\n- 错题当天整理，不隔夜\n\n## 要改的地方\n\n线代还是会算错符号，得单独抽时间练。");
        note1.setStatus("published");
        note1.setPublishTime(LocalDateTime.now().minusDays(3));
        note1.setDeleted(0);
        noteMapper.insert(note1);

        Note note2 = new Note();
        note2.setUserId(uid);
        note2.setNotebookId(book.getId());
        note2.setTitle("英语长难句拆解");
        note2.setContent("# 长难句\n\n先找主谓宾，再看从句修饰谁。\n\n> 例：The book that I bought yesterday is interesting.\n\n主语 the book，定语从句修饰 book。");
        note2.setStatus("draft");
        note2.setDeleted(0);
        noteMapper.insert(note2);

        // ---- 目标 + 里程碑 + 待办 ----
        Goal goal = new Goal();
        goal.setUserId(uid);
        goal.setName("考研初试上岸");
        goal.setDescription("总分冲 380，专业课不能拖后腿");
        goal.setThemeColor("#5B8C7B");
        goal.setDeadline(today.plusDays(60));
        goal.setStatus("doing");
        goal.setDeleted(0);
        goalMapper.insert(goal);

        Long m1 = createMilestone(goal.getId(), uid, "数学真题过完一遍", today.plusDays(20), 1, 1);
        Long m2 = createMilestone(goal.getId(), uid, "专业课背完第二轮", today.plusDays(40), 0, 2);
        createMilestone(goal.getId(), uid, "英语作文模板定稿", today.plusDays(55), 0, 3);

        createTodo(uid, goal.getId(), m1, "整理线性代数错题", "high", LocalDateTime.now().minusDays(1), 1);
        createTodo(uid, goal.getId(), m1, "做 2019 年数学真题", "high", LocalDateTime.of(today, LocalTime.of(21, 0)), 0);
        createTodo(uid, goal.getId(), m2, "背专业课第三章", "medium", LocalDateTime.of(today.plusDays(1), LocalTime.of(20, 0)), 0);
        createTodo(uid, goal.getId(), m2, "默写核心概念", "medium", LocalDateTime.of(today.plusDays(2), LocalTime.of(20, 0)), 0);
        createTodo(uid, null, null, "买一本新的错题本", "low", LocalDateTime.of(today.plusDays(3), LocalTime.of(18, 0)), 0);

        // 成长值汇总到用户表
        user.setTotalGrowth(growthSum);
        userMapper.updateById(user);

        log.info("演示数据初始化完成，账号 demo / demo123，累计成长值 {}", growthSum);
    }

    private Long createTag(Long uid, String name, String color) {
        Tag tag = new Tag();
        tag.setUserId(uid);
        tag.setName(name);
        tag.setColor(color);
        tag.setDeleted(0);
        tagMapper.insert(tag);
        return tag.getId();
    }

    private Long createMilestone(Long goalId, Long uid, String name, LocalDate planDate, int done, int sortNo) {
        Milestone m = new Milestone();
        m.setGoalId(goalId);
        m.setUserId(uid);
        m.setName(name);
        m.setPlanDate(planDate);
        m.setDone(done);
        m.setDoneTime(done == 1 ? LocalDateTime.now().minusDays(2) : null);
        m.setSortNo(sortNo);
        milestoneMapper.insert(m);
        return m.getId();
    }

    private void createTodo(Long uid, Long goalId, Long milestoneId, String title, String priority,
                            LocalDateTime deadline, int done) {
        Todo todo = new Todo();
        todo.setUserId(uid);
        todo.setGoalId(goalId);
        todo.setMilestoneId(milestoneId);
        todo.setTitle(title);
        todo.setPriority(priority);
        todo.setDeadline(deadline);
        todo.setDone(done);
        todo.setDoneTime(done == 1 ? LocalDateTime.now().minusHours(6) : null);
        todo.setDeleted(0);
        todoMapper.insert(todo);
    }
}
