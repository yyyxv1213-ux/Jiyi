package com.jiyi.common;

import com.baomidou.mybatisplus.core.metadata.IPage;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * 分页返回。字段名跟前面项目对齐，前端不用改习惯。
 */
public class PageResult<T> implements Serializable {

    private static final long serialVersionUID = 1L;

    private List<T> records;
    private long total;
    private long current;
    private long size;

    public PageResult() {
        this.records = new ArrayList<>();
    }

    public PageResult(List<T> records, long total, long current, long size) {
        this.records = records == null ? new ArrayList<>() : records;
        this.total = total;
        this.current = current;
        this.size = size;
    }

    /** mybatis-plus 的 IPage 直接转，省得每个 service 手动 new */
    public static <T> PageResult<T> of(IPage<T> page) {
        return new PageResult<>(page.getRecords(), page.getTotal(), page.getCurrent(), page.getSize());
    }

    /** 换一类对象返回，比如 entity 转 VO 之后还想保留分页信息 */
    public static <T> PageResult<T> of(IPage<?> page, List<T> records) {
        return new PageResult<>(records, page.getTotal(), page.getCurrent(), page.getSize());
    }

    public static <T> PageResult<T> empty(long current, long size) {
        return new PageResult<>(new ArrayList<>(), 0L, current, size);
    }

    public List<T> getRecords() {
        return records;
    }

    public void setRecords(List<T> records) {
        this.records = records;
    }

    public long getTotal() {
        return total;
    }

    public void setTotal(long total) {
        this.total = total;
    }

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
}
