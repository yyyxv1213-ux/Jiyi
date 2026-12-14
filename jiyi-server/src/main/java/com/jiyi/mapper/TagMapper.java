package com.jiyi.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.jiyi.entity.Tag;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface TagMapper extends BaseMapper<Tag> {

    /**
     * 标签是物理删除。
     * 原因很简单：uk_tag_user_name 这个唯一索引没带 deleted 列，
     * 逻辑删除之后同名标签再也建不出来，会直接撞索引报 500。
     */
    @Delete("DELETE FROM tag WHERE id = #{id} AND user_id = #{userId}")
    int hardDelete(@Param("id") Long id, @Param("userId") Long userId);

    @Delete("DELETE FROM tag WHERE user_id = #{userId}")
    int hardDeleteByUser(@Param("userId") Long userId);
}
