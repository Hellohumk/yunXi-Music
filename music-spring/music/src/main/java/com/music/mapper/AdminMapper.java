package com.music.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.music.entity.Admin;
import org.apache.ibatis.annotations.Select;

public interface AdminMapper extends BaseMapper<Admin> {

    @Select("select * from admin where name = #{name} and password = #{password}")
    Admin getAdminByNameAndPassword(String name, String password);
}
