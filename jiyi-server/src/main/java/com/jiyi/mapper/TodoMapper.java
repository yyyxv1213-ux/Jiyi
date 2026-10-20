package com.jiyi.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.jiyi.entity.Todo;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface TodoMapper extends BaseMapper<Todo> {
}
