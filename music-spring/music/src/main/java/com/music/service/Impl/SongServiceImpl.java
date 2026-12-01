package com.music.service.Impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.music.entity.Song;
import com.music.mapper.SongMapper;
import com.music.service.ISongServie;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class SongServiceImpl extends ServiceImpl<SongMapper, Song> implements ISongServie {

}
