package com.music.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.music.common.ErrorMessage;
import com.music.common.SuccessMessage;
import com.music.entity.Collect;
import com.music.service.ICollectService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import javax.servlet.http.HttpServletRequest;
import java.util.*;

@Slf4j
@RestController
@RequestMapping("/collection")
public class CollectController {

    @Autowired
    private ICollectService collectService;

    // 添加收藏的歌曲
    @PostMapping(value = "/add")
    public Object addCollection(@RequestBody Collect collect) {

        boolean res = collectService.addCollection(collect);

        if (res) {
            return new SuccessMessage<Boolean>("收藏成功", true).getMessage();
        } else {
            return new ErrorMessage("收藏失败,可能已经收藏过一次").getMessage();
        }
    }

    // 取消收藏的歌曲
    @DeleteMapping(value = "/delete")
    public Object deleteCollection(@RequestParam("userId") Integer userId, @RequestParam("songId") Integer songId) {
        log.info("用户{}取消收藏歌曲{}",userId,songId);
        boolean res = collectService.remove(new QueryWrapper<Collect>().eq("user_id", userId).eq("song_id", songId));
        if (res) {
            return new SuccessMessage<Boolean>("取消收藏", false).getMessage();
        } else {
            return new ErrorMessage("取消收藏失败,收藏中没有").getMessage();
        }
    }

    // 是否收藏歌曲
    @PostMapping(value = "/status")
    public Object isCollection(@RequestBody Collect collect) {

        boolean res = collectService.existSongId(collect.getUserId(), collect.getSongId());

        if (res) {
            return new SuccessMessage<Boolean>("已收藏", true).getMessage();
        } else {
            return new SuccessMessage<Boolean>("未收藏", false).getMessage();
        }
    }

    // 返回的指定用户 ID 收藏的列表
    @GetMapping(value = "/detail")
    public Object collectionOfUser(@RequestParam("userId") Integer userId) {
        log.info("用户{}查询收藏列表",userId);
        List<Collect> collectList = collectService.query().eq("user_id", userId).list();
        return new SuccessMessage<List<Collect>>("收藏列表",collectList).getMessage();
    }
}
