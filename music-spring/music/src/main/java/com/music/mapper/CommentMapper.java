package com.music.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.music.entity.Comment;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface CommentMapper extends BaseMapper<Comment> {

    @Select("select * from comment where song_id=#{songId}")
    List<Comment> listBySongId(String songId);

    @Select("select * from comment where song_list_id=#{songListId}")
    List<Comment> listBySongListId(String songListId);

    @Select("select song_id from comment where user_id=#{userId}")
    List<Integer> listIdsByUserId(String userId);
}
