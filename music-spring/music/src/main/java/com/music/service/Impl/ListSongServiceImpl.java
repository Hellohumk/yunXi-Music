package com.music.service.Impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.music.entity.ListSong;
import com.music.mapper.ListSongMapper;
import com.music.service.IListSongService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

@Service
@Slf4j
public class ListSongServiceImpl extends ServiceImpl<ListSongMapper, ListSong> implements IListSongService {

    @Resource
    private ListSongMapper listSongMapper;


    public boolean updateListSongMsg(ListSong listSong) {
        return listSongMapper.updateListSongMsg(listSong) > 0;
    }
    @Override
    public boolean removeBySongId(String songId){
        return listSongMapper.removeBySongId(songId)>0;
    }
}

