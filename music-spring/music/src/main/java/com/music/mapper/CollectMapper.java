package com.music.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.music.entity.Collect;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;


@Mapper
public interface CollectMapper extends BaseMapper<Collect> {

    //int insert(Collect record);
//
//    int insertSelective(Collect collect);
//
//    Collect selectByPrimaryKey(Integer id);
//
//    int updateByPrimaryKeySelective(Collect record);
//
//    int updateByPrimaryKey(Collect record);
//
    @Select("select count(*) from collect where user_id = #{userId} and song_id = #{songId}")
    Integer existSongId(Integer userId, Integer songId);
//
    @Select("delete from collect where user_id = #{userId} and song_id = #{songId}")
    Integer deleteCollect( Integer userId,Integer songId);
//
//    @Select("select * from collect where user_id = #{userId}")
//    List<Collect> collectionOfUser(Integer userId);



}
