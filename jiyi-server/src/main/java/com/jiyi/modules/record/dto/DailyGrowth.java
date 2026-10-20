package com.jiyi.modules.record.dto;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * 按天聚合的成长值，给热力图用。
 * 不是表实体，只是 mapper 里 group by 出来的结果载体。
 */
public class DailyGrowth implements Serializable {

    private static final long serialVersionUID = 1L;

    private LocalDate recordDate;
    private Integer growthSum;
    private Integer recordCount;

    public LocalDate getRecordDate() {
        return recordDate;
    }

    public void setRecordDate(LocalDate recordDate) {
        this.recordDate = recordDate;
    }

    public Integer getGrowthSum() {
        return growthSum;
    }

    public void setGrowthSum(Integer growthSum) {
        this.growthSum = growthSum;
    }

    public Integer getRecordCount() {
        return recordCount;
    }

    public void setRecordCount(Integer recordCount) {
        this.recordCount = recordCount;
    }
}
