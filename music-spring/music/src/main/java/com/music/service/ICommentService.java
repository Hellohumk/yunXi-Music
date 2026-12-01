package com.music.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.music.entity.Comment;

import java.util.List;

public interface ICommentService extends IService<Comment> {
    List<Comment> listBySongId(String songId);

    List<Comment> listBySongListId(String songListId);

    List<Integer> listIdsByUserId(String userId);
}
