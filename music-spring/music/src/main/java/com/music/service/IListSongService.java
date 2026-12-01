package com.music.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.music.entity.ListSong;

import java.util.List;

public interface IListSongService extends IService<ListSong> {

    boolean updateListSongMsg(ListSong listsong);

    boolean removeBySongId(String songId);
}
