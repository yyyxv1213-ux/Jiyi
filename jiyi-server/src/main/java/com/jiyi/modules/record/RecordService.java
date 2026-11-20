package com.jiyi.modules.record;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jiyi.common.BizException;
import com.jiyi.common.ErrorCode;
import com.jiyi.common.PageResult;
import com.jiyi.entity.GrowthRecord;
import com.jiyi.entity.RecordTag;
import com.jiyi.entity.SysUser;
import com.jiyi.entity.Tag;
import com.jiyi.mapper.GrowthRecordMapper;
import com.jiyi.mapper.RecordTagMapper;
import com.jiyi.mapper.SysUserMapper;
import com.jiyi.mapper.TagMapper;
import com.jiyi.modules.record.dto.RecordQuery;
import com.jiyi.modules.record.dto.RecordRequest;
import com.jiyi.modules.record.dto.RecordVO;
import com.jiyi.modules.record.dto.DailyGrowth;
import com.jiyi.modules.record.dto.HeatmapCell;
import com.jiyi.modules.tag.dto.TagVO;
import com.jiyi.security.SecurityUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 成长记录的业务逻辑。
 * 这里有个容易被忽略的点：记录的成长值会同步加到用户累计成长值上，
 * 所以新增/修改/删除都得算差值，不能只改记录表。
 */
@Service
public class RecordService {

    private final GrowthRecordMapper recordMapper;
    private final RecordTagMapper recordTagMapper;
    private final TagMapper tagMapper;
    private final SysUserMapper userMapper;

    public RecordService(GrowthRecordMapper recordMapper, RecordTagMapper recordTagMapper,
                         TagMapper tagMapper, SysUserMapper userMapper) {
        this.recordMapper = recordMapper;
        this.recordTagMapper = recordTagMapper;
        this.tagMapper = tagMapper;
        this.userMapper = userMapper;
    }

    @Transactional
    public Long create(RecordRequest request) {
        Long uid = SecurityUtils.userId();
        GrowthRecord record = new GrowthRecord();
        record.setUserId(uid);
        record.setContent(request.getContent().trim());
        record.setMood(request.getMood() == null ? 0 : request.getMood());
        record.setGrowthValue(request.getGrowthValue() == null ? 0 : request.getGrowthValue());
        record.setRecordDate(request.getRecordDate() == null ? LocalDate.now() : request.getRecordDate());
        record.setDeleted(0);
        recordMapper.insert(record);

        saveRecordTags(record.getId(), uid, request.getTagIds());
        adjustUserGrowth(uid, record.getGrowthValue());
        return record.getId();
    }

    @Transactional
    public void update(Long id, RecordRequest request) {
        GrowthRecord record = requireOwn(id);
        int oldValue = record.getGrowthValue() == null ? 0 : record.getGrowthValue();

        record.setContent(request.getContent().trim());
        record.setMood(request.getMood() == null ? 0 : request.getMood());
        record.setGrowthValue(request.getGrowthValue() == null ? 0 : request.getGrowthValue());
        if (request.getRecordDate() != null) {
            record.setRecordDate(request.getRecordDate());
        }
        recordMapper.updateById(record);

        // 标签是整体覆盖，先把老的清掉再按新的写
        clearRecordTags(id);
        saveRecordTags(id, record.getUserId(), request.getTagIds());

        adjustUserGrowth(record.getUserId(), record.getGrowthValue() - oldValue);
    }

    @Transactional
    public void delete(Long id) {
        GrowthRecord record = requireOwn(id);
        int value = record.getGrowthValue() == null ? 0 : record.getGrowthValue();
        clearRecordTags(id);
        recordMapper.deleteById(id);
        adjustUserGrowth(record.getUserId(), -value);
    }

    public RecordVO detail(Long id) {
        GrowthRecord record = requireOwn(id);
        Map<Long, List<TagVO>> tagMap = loadTags(Collections.singletonList(id));
        return toVO(record, tagMap.get(id));
    }

    public PageResult<RecordVO> page(RecordQuery query) {
        Long uid = SecurityUtils.userId();

        // 按标签筛的时候得先拿到记录 id 集合，标签在中间表里，没法直接连
        List<Long> idFilter = null;
        if (query.getTagId() != null) {
            List<RecordTag> relations = recordTagMapper.selectList(
                    new LambdaQueryWrapper<RecordTag>().eq(RecordTag::getTagId, query.getTagId()));
            idFilter = relations.stream().map(RecordTag::getRecordId).distinct().collect(Collectors.toList());
            if (idFilter.isEmpty()) {
                return PageResult.empty(query.getCurrent(), query.getSize());
            }
        }

        LambdaQueryWrapper<GrowthRecord> wrapper = new LambdaQueryWrapper<GrowthRecord>()
                .eq(GrowthRecord::getUserId, uid)
                .in(idFilter != null, GrowthRecord::getId, idFilter)
                .ge(query.getMoodMin() != null, GrowthRecord::getMood, query.getMoodMin())
                .le(query.getMoodMax() != null, GrowthRecord::getMood, query.getMoodMax());

        if (StringUtils.hasText(query.getMonth())) {
            YearMonth ym = YearMonth.parse(query.getMonth());
            wrapper.ge(GrowthRecord::getRecordDate, ym.atDay(1))
                    .le(GrowthRecord::getRecordDate, ym.atEndOfMonth());
        }
        wrapper.orderByDesc(GrowthRecord::getRecordDate).orderByDesc(GrowthRecord::getId);

        IPage<GrowthRecord> page = recordMapper.selectPage(new Page<>(query.getCurrent(), query.getSize()), wrapper);
        List<Long> ids = page.getRecords().stream().map(GrowthRecord::getId).collect(Collectors.toList());
        Map<Long, List<TagVO>> tagMap = loadTags(ids);

        List<RecordVO> voList = new ArrayList<>();
        for (GrowthRecord record : page.getRecords()) {
            voList.add(toVO(record, tagMap.get(record.getId())));
        }
        return PageResult.of(page, voList);
    }

    /**
     * 某一天的记录，时光机回溯用。
     */
    public List<RecordVO> listByDate(LocalDate date) {
        Long uid = SecurityUtils.userId();
        List<GrowthRecord> records = recordMapper.selectList(new LambdaQueryWrapper<GrowthRecord>()
                .eq(GrowthRecord::getUserId, uid)
                .eq(GrowthRecord::getRecordDate, date)
                .orderByDesc(GrowthRecord::getId));
        Map<Long, List<TagVO>> tagMap = loadTags(records.stream().map(GrowthRecord::getId).collect(Collectors.toList()));
        List<RecordVO> result = new ArrayList<>(records.size());
        for (GrowthRecord record : records) {
            result.add(toVO(record, tagMap.get(record.getId())));
        }
        return result;
    }

    /**
     * 某个标签下的记录，标签聚合页要用。
     */
    public List<RecordVO> listByTag(Long tagId, int limit) {
        Long uid = SecurityUtils.userId();
        List<RecordTag> relations = recordTagMapper.selectList(
                new LambdaQueryWrapper<RecordTag>().eq(RecordTag::getTagId, tagId));
        if (relations.isEmpty()) {
            return new ArrayList<>();
        }
        List<Long> ids = relations.stream().map(RecordTag::getRecordId).distinct().collect(Collectors.toList());
        int safeLimit = Math.max(1, Math.min(limit, 50));
        List<GrowthRecord> records = recordMapper.selectList(new LambdaQueryWrapper<GrowthRecord>()
                .eq(GrowthRecord::getUserId, uid)
                .in(GrowthRecord::getId, ids)
                .orderByDesc(GrowthRecord::getRecordDate)
                .last("LIMIT " + safeLimit));

        Map<Long, List<TagVO>> tagMap = loadTags(records.stream().map(GrowthRecord::getId).collect(Collectors.toList()));
        List<RecordVO> result = new ArrayList<>(records.size());
        for (GrowthRecord record : records) {
            result.add(toVO(record, tagMap.get(record.getId())));
        }
        return result;
    }

    /**
     * 近一年的热力图数据。
     * 数据库只返回有记录的那些天，这里补成完整的 365 天，
     * 省得前端自己算日期缺口——日历上少一天整个格子会错位。
     */
    public List<HeatmapCell> heatmap() {
        Long uid = SecurityUtils.userId();
        LocalDate end = LocalDate.now();
        LocalDate start = end.minusDays(364);

        List<DailyGrowth> dailyList = recordMapper.selectDailyGrowth(uid, start);
        Map<LocalDate, DailyGrowth> index = new HashMap<>();
        for (DailyGrowth daily : dailyList) {
            index.put(daily.getRecordDate(), daily);
        }

        List<HeatmapCell> cells = new ArrayList<>(365);
        LocalDate cursor = start;
        while (!cursor.isAfter(end)) {
            DailyGrowth daily = index.get(cursor);
            if (daily == null) {
                cells.add(new HeatmapCell(cursor, 0, 0));
            } else {
                cells.add(new HeatmapCell(cursor, daily.getGrowthSum(), daily.getRecordCount()));
            }
            cursor = cursor.plusDays(1);
        }
        return cells;
    }

    /**
     * 把一条记录挂的标签读出来，按记录 id 分组。
     * 批量搞一次，别在循环里一条条查。
     */
    public Map<Long, List<TagVO>> loadTags(List<Long> recordIds) {
        if (recordIds == null || recordIds.isEmpty()) {
            return Collections.emptyMap();
        }
        List<RecordTag> relations = recordTagMapper.selectList(
                new LambdaQueryWrapper<RecordTag>().in(RecordTag::getRecordId, recordIds));
        if (relations.isEmpty()) {
            return Collections.emptyMap();
        }
        Set<Long> tagIds = relations.stream().map(RecordTag::getTagId).collect(Collectors.toSet());
        List<Tag> tags = tagMapper.selectBatchIds(tagIds);
        Map<Long, Tag> tagIndex = new HashMap<>();
        for (Tag tag : tags) {
            tagIndex.put(tag.getId(), tag);
        }

        Map<Long, List<TagVO>> result = new HashMap<>();
        for (RecordTag relation : relations) {
            Tag tag = tagIndex.get(relation.getTagId());
            if (tag == null) {
                continue;
            }
            result.computeIfAbsent(relation.getRecordId(), k -> new ArrayList<>())
                    .add(new TagVO(tag.getId(), tag.getName(), tag.getColor()));
        }
        return result;
    }

    private void saveRecordTags(Long recordId, Long uid, List<Long> tagIds) {
        if (tagIds == null || tagIds.isEmpty()) {
            return;
        }
        // 只认自己的标签，防止传别人的 id 进来
        List<Tag> ownTags = tagMapper.selectList(new LambdaQueryWrapper<Tag>()
                .eq(Tag::getUserId, uid)
                .in(Tag::getId, new ArrayList<>(new HashSet<>(tagIds))));
        for (Tag tag : ownTags) {
            recordTagMapper.insert(new RecordTag(recordId, tag.getId()));
        }
    }

    private void clearRecordTags(Long recordId) {
        recordTagMapper.delete(new LambdaQueryWrapper<RecordTag>().eq(RecordTag::getRecordId, recordId));
    }

    private GrowthRecord requireOwn(Long id) {
        GrowthRecord record = recordMapper.selectById(id);
        if (record == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND);
        }
        if (!record.getUserId().equals(SecurityUtils.userId())) {
            throw new BizException(ErrorCode.FORBIDDEN);
        }
        return record;
    }

    private void adjustUserGrowth(Long uid, int delta) {
        if (delta == 0) {
            return;
        }
        SysUser user = userMapper.selectById(uid);
        if (user == null) {
            return;
        }
        int total = (user.getTotalGrowth() == null ? 0 : user.getTotalGrowth()) + delta;
        user.setTotalGrowth(Math.max(total, 0));
        userMapper.updateById(user);
    }

    private RecordVO toVO(GrowthRecord record, List<TagVO> tags) {
        RecordVO vo = new RecordVO();
        vo.setId(record.getId());
        vo.setContent(record.getContent());
        vo.setMood(record.getMood());
        vo.setGrowthValue(record.getGrowthValue());
        vo.setRecordDate(record.getRecordDate());
        vo.setCreateTime(record.getCreateTime());
        vo.setTags(tags == null ? new ArrayList<>() : tags);
        return vo;
    }
}
