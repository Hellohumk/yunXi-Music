package com.music.service;

import com.music.entity.Comment;
import com.music.entity.Song;

import java.util.List;

public interface RecommendService {

    List<Integer> recommendBasedOnSongCommentExistence(List<Comment> comments, String targetUserId, int topN);
}
