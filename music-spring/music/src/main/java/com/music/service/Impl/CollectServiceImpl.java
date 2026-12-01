package com.music.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.music.common.ErrorMessage;
import com.music.entity.Collect;
import com.music.mapper.CollectMapper;
import com.music.service.ICollectService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;


@Service
@Slf4j
public class CollectServiceImpl extends ServiceImpl<CollectMapper, Collect> implements ICollectService {

    @Autowired
    private CollectMapper collectMapper;

    /**
     * 向集合中添加元素
     *
     * @param collect 要添加的元素
     * @return 如果添加成功返回true，否则返回false
     */
    @Override
    public boolean addCollection(Collect collect) {
        //判断是否该歌曲是否已经存在
        if(collectMapper.existSongId(collect.getUserId(), collect.getSongId()) > 0) {
            return false;
        }
        log.info("添加用户{}的歌曲收藏", collect.getUserId());
        collect.setCreateTime(LocalDateTime.now());
        return collectMapper.insert(collect) > 0 ? true : false;
    }

    /**
     * 判断某个用户是否收藏了某首歌
     *
     * @param userId 用户ID
     * @param songId 歌曲ID
     * @return 如果用户收藏了该歌曲，则返回true；否则返回false
     */
    @Override
    public boolean existSongId(Integer userId, Integer songId) {
        log.info("判断用户{}是否收藏了歌曲{}", userId, songId);
        return collectMapper.existSongId(userId, songId) > 0 ? true : false;
    }

    @Override
    public boolean deleteCollect(Integer userId, Integer songId) {
        log.info("删除用户{}的歌曲收藏", userId);
        Integer count = collectMapper.deleteCollect(userId, songId);
        if(count !=null) {
            return true ;
        }
        return false;
    }

//    @Override
//    public List<Collect> collectionOfUser(Integer userId) {
//
//        return collectMapper.collectionOfUser(userId);
//    }
}
