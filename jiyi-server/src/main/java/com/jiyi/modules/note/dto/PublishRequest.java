package com.jiyi.modules.note.dto;

/**
 * 发布笔记的入参。
 * 勾了 syncToRecord 就会顺手生成一条成长记录，成长值和情绪可以自己定。
 */
public class PublishRequest {

    private Boolean syncToRecord = Boolean.FALSE;

    private Integer growthValue;

    private Integer mood;

    public Boolean getSyncToRecord() {
        return syncToRecord;
    }

    public void setSyncToRecord(Boolean syncToRecord) {
        this.syncToRecord = syncToRecord;
    }

    public Integer getGrowthValue() {
        return growthValue;
    }

    public void setGrowthValue(Integer growthValue) {
        this.growthValue = growthValue;
    }

    public Integer getMood() {
        return mood;
    }

    public void setMood(Integer mood) {
        this.mood = mood;
    }
}
