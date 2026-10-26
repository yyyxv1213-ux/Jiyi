package com.jiyi.modules.record.dto;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import java.time.LocalDate;
import java.util.List;

/**
 * 新增/编辑成长记录的入参。
 * 情绪和成长值都有范围，前端滑块理论上不会越界，但后端还是得兜一道，别信客户端。
 */
public class RecordRequest {

    @NotBlank(message = "记录内容不能为空")
    @Size(max = 2000, message = "一条记录最多 2000 字")
    private String content;

    @Min(value = -5, message = "情绪值不能小于 -5")
    @Max(value = 5, message = "情绪值不能大于 5")
    private Integer mood;

    @Min(value = 0, message = "成长值不能小于 0")
    @Max(value = 10, message = "成长值不能大于 10")
    private Integer growthValue;

    /** 不传就按今天算 */
    private LocalDate recordDate;

    /** 挂的标签，可以不传 */
    private List<Long> tagIds;

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public Integer getMood() {
        return mood;
    }

    public void setMood(Integer mood) {
        this.mood = mood;
    }

    public Integer getGrowthValue() {
        return growthValue;
    }

    public void setGrowthValue(Integer growthValue) {
        this.growthValue = growthValue;
    }

    public LocalDate getRecordDate() {
        return recordDate;
    }

    public void setRecordDate(LocalDate recordDate) {
        this.recordDate = recordDate;
    }

    public List<Long> getTagIds() {
        return tagIds;
    }

    public void setTagIds(List<Long> tagIds) {
        this.tagIds = tagIds;
    }
}
