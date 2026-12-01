package com.music.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.music.entity.Collect;

import java.util.List;

public interface ICollectService extends IService<Collect>{
    boolean addCollection(Collect collect);

    boolean deleteCollect(Integer userId, Integer songId);
    boolean existSongId(Integer userId, Integer songId);

    //List<Collect> collectionOfUser(Integer userId);
}
