package com.music.controller;

import com.music.common.SuccessMessage;
import com.music.entity.Song;
import com.music.service.ICommentService;
import com.music.service.RecommendService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/recommend")
public class RecommendController {

    @Autowired
    private RecommendService recommendService;
    @Autowired
    private ICommentService commentService;

    @GetMapping("/list")
    public Object list(@RequestParam("userId") String userId) {
        log.info("推荐歌单:{}", userId);
        return new SuccessMessage<List<Integer>>("推荐成功",recommendService.recommendBasedOnSongCommentExistence(commentService.list(), userId,10)).getMessage();
    }
}
