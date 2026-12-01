package com.music.controller;


import com.music.common.ErrorMessage;
import com.music.common.SuccessMessage;
import com.music.entity.RankList;
import com.music.service.IRankListService;
import lombok.extern.slf4j.Slf4j;

import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/rankList")
public class RankListController {
    @Resource
    private IRankListService rankListService;

    //查歌单的平均分

    @GetMapping()
    public Object getRankList(@RequestParam("songListId") String songListId) {
        List<RankList> list = rankListService.query().eq("songListId", songListId).list();
        if (list == null || list.isEmpty()) {
            return new SuccessMessage<Number>(null, 0).getMessage();
        }
        int sum = 0;
        for (RankList rankList : list) {
            sum += rankList.getScore();
        }
        return new SuccessMessage<Number>(null, sum/list.size()).getMessage();
    }

    //评分
    @PostMapping("/add")
    public Object add(@RequestBody RankList rankList) {
        log.info("添加评分: {}", rankList.getScore());
        RankList one = rankListService.query().eq("consumerId", rankList.getConsumerId()).eq("songListId", rankList.getSongListId()).one();
        if(one != null) {
            return new ErrorMessage("评分失败，一个用户只能评分一次").getMessage();
        }
        rankListService.save(rankList);
        return new SuccessMessage("评分成功").getMessage();
    }

    @GetMapping("/user")
    public Object getUserRank(@RequestParam("consumerId") String consumerId, @RequestParam("songListId") String songListId) {
        log.info("用户{}查询评分", consumerId);
        RankList rankList = rankListService.query().eq("consumerId", consumerId).eq("songListId", songListId).one();
        if (rankList == null) {
           return new ErrorMessage("查询失败").getMessage();
        }
        return new SuccessMessage<Number>(null, rankList.getScore()).getMessage();
    }
}
