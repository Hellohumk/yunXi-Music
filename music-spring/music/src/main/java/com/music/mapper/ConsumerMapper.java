package com.music.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.music.entity.Consumer;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

public interface ConsumerMapper extends BaseMapper<Consumer> {

    @Select("select * from consumer where username = #{username} and password = #{password}")
    boolean getByNameAndPassword(String name, String password);
}
