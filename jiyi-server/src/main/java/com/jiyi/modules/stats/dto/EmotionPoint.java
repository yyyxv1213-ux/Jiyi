package com.jiyi.modules.stats.dto;

import java.time.LocalDate;

/**
 * 情绪趋势的一个点：某天的平均情绪值。
 * 没有记录的那天 mood 给 null，前端折线断开就行，不要硬填 0，
 * 填 0 会把"没记录"和"心情一般"混在一起。
 */
public class EmotionPoint {

    private LocalDate date;
    private Double mood;

    public EmotionPoint() {
    }

    public EmotionPoint(LocalDate date, Double mood) {
        this.date = date;
        this.mood = mood;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public Double getMood() {
        return mood;
    }

    public void setMood(Double mood) {
        this.mood = mood;
    }
}
