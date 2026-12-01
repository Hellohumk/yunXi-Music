package com.music.controller;

import com.baomidou.mybatisplus.extension.conditions.query.QueryChainWrapper;
import com.music.common.ErrorMessage;
import com.music.common.FatalMessage;
import com.music.common.SuccessMessage;
import com.music.entity.Comment;
import com.music.service.ICommentService;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.jdbc.Null;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;


@Slf4j
@RestController
@RequestMapping("/comment")
public class CommentController {

    @Autowired
    private ICommentService commentService;
    
    @PostMapping("/add")
    public Object addComment(@RequestBody Comment comment){
        //一个人可以输入多个评论,传过来的type必须有，所以对type进行判断
        log.info("用户{}添加评论",comment.getUserId());
        comment.setCreateTime(LocalDateTime.now());
        boolean save = commentService.save(comment);
        if(!save){
           return new ErrorMessage("评论是失败").getMessage();
        }
        return new SuccessMessage<Null>("评论成功").getMessage();
    }

    //Todo 竟然是get，逆天，url也是逆天
    @GetMapping("/delete")
    public Object deleteComment(HttpServletRequest req) {
        String id = req.getParameter("id");
        log.info("删除{}的评论",id);
        boolean res = commentService.removeById(id);
        if (res) {
            return new SuccessMessage<Null>("删除成功").getMessage();
        } else {
            return new ErrorMessage("删除失败").getMessage();
        }
    }


    @GetMapping("/song/detail")
    public Object detailComment(HttpServletRequest req) {
        String songId = req.getParameter("songId");
        log.info("查询{}的评论",songId);
        List<Comment> comments= commentService.listBySongId(songId);
        if (comments == null) {
            return new ErrorMessage("查询失败").getMessage();
        }
        return new SuccessMessage<List<Comment>>("查询成功",comments).getMessage();
    }

    @GetMapping("/songList/detail")
    public Object songListDetail(HttpServletRequest req) {
        String songListId = req.getParameter("songListId");
        log.info("查询{}的评论",songListId);
        List<Comment> comments= commentService.listBySongListId(songListId);
        if (comments == null) {
            return new ErrorMessage("查询失败").getMessage();
        }
        return new SuccessMessage<List<Comment>>(null,comments).getMessage();
    }

    //点赞
    @PostMapping("/like")
    public Object likeComment(@RequestBody Comment comment) {
        //判断传过来的是歌单还是对歌曲的点赞
        log.info("点赞");
        if (comment.getSongId() == null) {
            //处理的就是歌单
            if (commentService.updateById(comment)) {
                return new SuccessMessage<Null>("歌单点赞成功").getMessage();
            }
            return new ErrorMessage("点赞失败").getMessage();
        } else {
            if (commentService.updateById(comment)) {
                return new SuccessMessage<Null>("歌曲点赞成功").getMessage();
            }
            return new ErrorMessage("点赞失败").getMessage();
        }
    }
}
