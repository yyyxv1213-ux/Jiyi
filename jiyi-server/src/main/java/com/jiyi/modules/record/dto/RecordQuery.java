package com.jiyi.modules.record.dto;

/**
 * 记录列表的查询条件。
 * month 传 yyyy-MM 格式，跟标签筛选、情绪区间可以叠加。
 */
public class RecordQuery {

    private long current = 1;
    private long size = 10;
    private Long tagId;
    private Integer moodMin;
    private Integer moodMax;
    private String month;

    public long getCurrent() {
        return current;
    }

    public void setCurrent(long current) {
        this.current = current;
    }

    public long getSize() {
        return size;
    }

    public void setSize(long size) {
        this.size = size;
    }

    public Long getTagId() {
        return tagId;
    }

    public void setTagId(Long tagId) {
        this.tagId = tagId;
    }

    public Integer getMoodMin() {
        return moodMin;
    }

    public void setMoodMin(Integer moodMin) {
        this.moodMin = moodMin;
    }

    public Integer getMoodMax() {
        return moodMax;
    }

    public void setMoodMax(Integer moodMax) {
        this.moodMax = moodMax;
    }

    public String getMonth() {
        return month;
    }

    public void setMonth(String month) {
        this.month = month;
    }
}
