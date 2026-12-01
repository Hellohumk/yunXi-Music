package com.music.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.mapper.Mapper;
import com.music.entity.ListSong;
import org.apache.ibatis.annotations.Delete;

import java.util.List;

public interface ListSongMapper extends BaseMapper<ListSong> {
    List<ListSong> allListSong();

    int updateListSongMsg(ListSong listSong);

    int deleteListSong(Integer songId);

    int insertSelective(ListSong listSong);

    List<ListSong> listSongOfSongId(Integer songListId);

    @Delete("delete from list_song where song_id=#{songId}")
    int removeBySongId(String songId);
}
