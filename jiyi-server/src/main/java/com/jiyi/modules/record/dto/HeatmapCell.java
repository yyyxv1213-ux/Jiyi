package com.jiyi.modules.record.dto;

import java.time.LocalDate;

/**
 * 热力图上的一个小格子。
 * 一整年 365 个格子都返回，没记记录的那天 value 是 0，前端画的时候颜色浅一点就行。
 */
public class HeatmapCell {

    private LocalDate date;
    private Integer value;
    private Integer count;

    public HeatmapCell() {
    }

    public HeatmapCell(LocalDate date, Integer value, Integer count) {
        this.date = date;
        this.value = value;
        this.count = count;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public Integer getValue() {
        return value;
    }

    public void setValue(Integer value) {
        this.value = value;
    }

    public Integer getCount() {
        return count;
    }

    public void setCount(Integer count) {
        this.count = count;
    }
}
