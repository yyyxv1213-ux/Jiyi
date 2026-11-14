package com.jiyi.modules.achievement;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.jiyi.entity.BadgeDict;
import com.jiyi.entity.Goal;
import com.jiyi.entity.GrowthRecord;
import com.jiyi.entity.Note;
import com.jiyi.entity.SysUser;
import com.jiyi.entity.Todo;
import com.jiyi.entity.UserBadge;
import com.jiyi.mapper.BadgeDictMapper;
import com.jiyi.mapper.GoalMapper;
import com.jiyi.mapper.GrowthRecordMapper;
import com.jiyi.mapper.NoteMapper;
import com.jiyi.mapper.SysUserMapper;
import com.jiyi.mapper.UserBadgeMapper;
import com.jiyi.modules.achievement.dto.BadgeVO;
import com.jiyi.security.SecurityUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 成就徽章。
 *
 * 判定逻辑刻意做得很简单：每次进统计页拉一次指标，够阈值就发。
 * 不做定时任务，也不做事件驱动——用户量就这么点，没必要上那套。
 */
@Service
public class AchievementService {

    private static final Logger log = LoggerFactory.getLogger(AchievementService.class);

    private final BadgeDictMapper badgeDictMapper;
    private final UserBadgeMapper userBadgeMapper;
    private final SysUserMapper userMapper;
    private final GrowthRecordMapper recordMapper;
    private final NoteMapper noteMapper;
    private final GoalMapper goalMapper;

    public AchievementService(BadgeDictMapper badgeDictMapper, UserBadgeMapper userBadgeMapper,
                              SysUserMapper userMapper, GrowthRecordMapper recordMapper,
                              NoteMapper noteMapper, GoalMapper goalMapper) {
        this.badgeDictMapper = badgeDictMapper;
        this.userBadgeMapper = userBadgeMapper;
        this.userMapper = userMapper;
        this.recordMapper = recordMapper;
        this.noteMapper = noteMapper;
        this.goalMapper = goalMapper;
    }

    /**
     * 先把该发的徽章发一遍，再把整个徽章墙返回。
     */
    public List<BadgeVO> refreshAndList() {
        Long uid = SecurityUtils.userId();
        Map<String, Integer> metrics = collectMetrics(uid);

        List<UserBadge> owned = userBadgeMapper.selectList(
                new LambdaQueryWrapper<UserBadge>().eq(UserBadge::getUserId, uid));
        Set<String> ownedCodes = new HashSet<>();
        Map<String, UserBadge> ownedIndex = new HashMap<>();
        for (UserBadge badge : owned) {
            ownedCodes.add(badge.getBadgeCode());
            ownedIndex.put(badge.getBadgeCode(), badge);
        }

        List<BadgeDict> dicts = badgeDictMapper.selectList(
                new LambdaQueryWrapper<BadgeDict>().orderByAsc(BadgeDict::getId));
        for (BadgeDict dict : dicts) {
            if (ownedCodes.contains(dict.getCode())) {
                continue;
            }
            int actual = metrics.getOrDefault(dict.getRuleType(), 0);
            if (actual >= dict.getThreshold()) {
                grant(uid, dict.getCode());
            }
        }

        // 发完之后重新读一次，保证返回的就是库里真实状态
        List<UserBadge> fresh = userBadgeMapper.selectList(
                new LambdaQueryWrapper<UserBadge>().eq(UserBadge::getUserId, uid));
        Map<String, UserBadge> freshIndex = new HashMap<>();
        for (UserBadge badge : fresh) {
            freshIndex.put(badge.getBadgeCode(), badge);
        }

        List<BadgeVO> result = new ArrayList<>(dicts.size());
        for (BadgeDict dict : dicts) {
            BadgeVO vo = new BadgeVO();
            vo.setCode(dict.getCode());
            vo.setName(dict.getName());
            vo.setDescription(dict.getDescription());
            vo.setIcon(dict.getIcon());
            UserBadge got = freshIndex.get(dict.getCode());
            vo.setAchieved(got != null);
            vo.setAchieveTime(got == null ? null : got.getAchieveTime());
            result.add(vo);
        }
        return result;
    }

    public int countOwned(Long uid) {
        Long count = userBadgeMapper.selectCount(new LambdaQueryWrapper<UserBadge>().eq(UserBadge::getUserId, uid));
        return count == null ? 0 : count.intValue();
    }

    /**
     * 连续记录天数。
     * 今天还没记的话从昨天往前数，不然早上打开统计页会看到连着 0 天，挺打击人的。
     */
    public int streakDays(Long uid) {
        List<LocalDate> dates = recordMapper.selectRecordDatesDesc(uid);
        if (dates == null || dates.isEmpty()) {
            return 0;
        }
        Set<LocalDate> dateSet = new HashSet<>(dates);
        LocalDate today = LocalDate.now();
        LocalDate cursor;
        if (dateSet.contains(today)) {
            cursor = today;
        } else if (dateSet.contains(today.minusDays(1))) {
            cursor = today.minusDays(1);
        } else {
            return 0;
        }

        int streak = 0;
        while (dateSet.contains(cursor)) {
            streak++;
            cursor = cursor.minusDays(1);
        }
        return streak;
    }

    public Map<String, Integer> collectMetrics(Long uid) {
        Map<String, Integer> metrics = new HashMap<>();

        SysUser user = userMapper.selectById(uid);
        metrics.put("growth_total", user == null || user.getTotalGrowth() == null ? 0 : user.getTotalGrowth());

        Long recordCount = recordMapper.selectCount(new LambdaQueryWrapper<GrowthRecord>().eq(GrowthRecord::getUserId, uid));
        metrics.put("record_count", recordCount == null ? 0 : recordCount.intValue());

        Long noteCount = noteMapper.selectCount(new LambdaQueryWrapper<Note>().eq(Note::getUserId, uid));
        metrics.put("note_count", noteCount == null ? 0 : noteCount.intValue());

        Long goalDone = goalMapper.selectCount(new LambdaQueryWrapper<Goal>()
                .eq(Goal::getUserId, uid).eq(Goal::getStatus, "done"));
        metrics.put("goal_done", goalDone == null ? 0 : goalDone.intValue());

        metrics.put("streak_days", streakDays(uid));
        return metrics;
    }

    private void grant(Long uid, String code) {
        UserBadge badge = new UserBadge();
        badge.setUserId(uid);
        badge.setBadgeCode(code);
        badge.setAchieveTime(LocalDateTime.now());
        try {
            userBadgeMapper.insert(badge);
        } catch (DuplicateKeyException e) {
            // 并发下两个请求同时判定通过会撞唯一索引，吞掉就行，结果是幂等的
            log.debug("徽章 {} 已经发过了", code);
        }
    }
}
