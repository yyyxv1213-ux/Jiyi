package com.jiyi.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.jiyi.entity.GrowthRecord;
import com.jiyi.modules.record.dto.DailyGrowth;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;
import java.util.List;

@Mapper
public interface GrowthRecordMapper extends BaseMapper<GrowthRecord> {

    /**
     * 按天把成长值加起来，热力图用。
     * 直接让数据库 group by 比把一年的记录全捞出来在内存里算省事。
     */
    @Select("SELECT record_date AS recordDate, SUM(growth_value) AS growthSum, COUNT(*) AS recordCount "
            + "FROM growth_record "
            + "WHERE user_id = #{userId} AND deleted = 0 AND record_date >= #{start} "
            + "GROUP BY record_date ORDER BY record_date")
    List<DailyGrowth> selectDailyGrowth(@Param("userId") Long userId, @Param("start") LocalDate start);

    /**
     * 有记录的那些日期，倒序。
     * 算连续记录天数用，直接在 sql 里 distinct 掉重复日期，别捞全量记录回来。
     */
    @Select("SELECT DISTINCT record_date FROM growth_record "
            + "WHERE user_id = #{userId} AND deleted = 0 ORDER BY record_date DESC")
    List<LocalDate> selectRecordDatesDesc(@Param("userId") Long userId);
}
