package com.music.service.Impl;

import com.music.entity.Comment;
import com.music.entity.Song;
import com.music.service.ICommentService;
import com.music.service.ISongServie;
import com.music.service.RecommendService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class RecommendServiceImpl implements RecommendService {

    @Autowired
    private ICommentService commentService;

    @Autowired
    private ISongServie songServie;

    /**
     * 根据用户是否评论过歌曲来推荐歌曲
     * @param comments 评论列表
     * @param targetUserId 目标用户 ID
     * @param topN 推荐歌曲数量
     * @return 推荐的歌曲列表
     */
    public List<Integer> recommendBasedOnSongCommentExistence(List<Comment> comments, String targetUserId, int topN) {
        // 提取目标用户评论过的歌曲 ID
        List<Integer> ids = commentService.listIdsByUserId(targetUserId);
        Set<Integer> targetUserCommentedSongIds = new HashSet<>(ids);
        //System.out.println(targetUserCommentedSongIds);

        // 统计其他用户与目标用户共同评论歌曲的数量
        Map<String, Integer> userCommonCommentCount = new HashMap<>();
        for (Comment comment : comments) {
            if (comment.getType() == 0
                    && comment.getSongId() != null
                    && !comment.getUserId().equals(targetUserId)) {
                String otherUserId = String.valueOf(comment.getUserId());
                Integer songId = comment.getSongId();
                if (targetUserCommentedSongIds.contains(songId)) {
                    userCommonCommentCount.put(otherUserId,
                            userCommonCommentCount.getOrDefault(otherUserId, 0) + 1);
                }
            }
        }

        // 找出与目标用户共同评论歌曲最多的 K 个用户（这里 K 取 10）
        List<String> similarUsers = userCommonCommentCount.entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                .limit(10)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());

        // 提取相似用户评论过但目标用户未评论过的歌曲 ID
        Set<Integer> recommendedSongIds = new HashSet<>();
        for (Comment comment : comments) {
            if (comment.getType() == 0
                    && comment.getSongId() != null
                    && similarUsers.contains(String.valueOf(comment.getUserId()))) {
                Integer songId = comment.getSongId();
                if (!targetUserCommentedSongIds.contains(songId)) {
                    recommendedSongIds.add(songId);
                }
            }
        }

        // 取前 N 个推荐的歌曲 ID
        List<Integer> topRecommendedSongIds = recommendedSongIds.stream()
                .limit(topN)
                .collect(Collectors.toList());

        // 根据歌曲 ID 获取歌曲列表
        return topRecommendedSongIds;
    }
}