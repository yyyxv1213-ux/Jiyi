package com.jiyi.modules.stats.dto;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * 周/月复盘报告。
 * summary 是按模板拼出来的几句话，不是大模型生成的，纯本地规则。
 */
public class ReviewReportVO {

    private String period;
    private LocalDate startDate;
    private LocalDate endDate;
    private int recordCount;
    private int growthAdded;
    private int todoDone;
    private int noteCount;
    private Double avgMood;
    private String summary;
    private List<String> highlights = new ArrayList<>();

    public String getPeriod() {
        return period;
    }

    public void setPeriod(String period) {
        this.period = period;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public int getRecordCount() {
        return recordCount;
    }

    public void setRecordCount(int recordCount) {
        this.recordCount = recordCount;
    }

    public int getGrowthAdded() {
        return growthAdded;
    }

    public void setGrowthAdded(int growthAdded) {
        this.growthAdded = growthAdded;
    }

    public int getTodoDone() {
        return todoDone;
    }

    public void setTodoDone(int todoDone) {
        this.todoDone = todoDone;
    }

    public int getNoteCount() {
        return noteCount;
    }

    public void setNoteCount(int noteCount) {
        this.noteCount = noteCount;
    }

    public Double getAvgMood() {
        return avgMood;
    }

    public void setAvgMood(Double avgMood) {
        this.avgMood = avgMood;
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public List<String> getHighlights() {
        return highlights;
    }

    public void setHighlights(List<String> highlights) {
        this.highlights = highlights;
    }
}
