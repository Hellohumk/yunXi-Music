package com.music.service.Impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.music.entity.Comment;
import com.music.mapper.CommentMapper;
import com.music.service.ICommentService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

@Slf4j
@Service
public class CommentServiceImpl extends ServiceImpl<CommentMapper, Comment> implements ICommentService {

    @Autowired
    private CommentMapper commentMapper;

    @Override
    public List<Comment> listBySongId(String songId) {
        return commentMapper.listBySongId(songId);
    }

    public List<Comment> listBySongListId(String songListId){
        return commentMapper.listBySongListId(songListId);
    }

    @Override
    public List<Integer> listIdsByUserId(String userId) {
        List<Integer> ids = commentMapper.listIdsByUserId(userId);
        if (ids == null) {
            return Collections.emptyList();
        }
        return ids;
    }
}
