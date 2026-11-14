package com.jiyi.modules.stats.dto;

/**
 * 成长来源占比。
 * 按行为次数算，不按成长值算——因为笔记和待办给的成长值是配置的，
 * 按值算会显得很随机，按次数用户看得懂。
 */
public class SourceShare {

    private String source;
    private int count;
    private int percent;

    public SourceShare() {
    }

    public SourceShare(String source, int count, int percent) {
        this.source = source;
        this.count = count;
        this.percent = percent;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public int getCount() {
        return count;
    }

    public void setCount(int count) {
        this.count = count;
    }

    public int getPercent() {
        return percent;
    }

    public void setPercent(int percent) {
        this.percent = percent;
    }
}
