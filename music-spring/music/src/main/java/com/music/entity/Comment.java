package com.music.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;
import java.util.Date;

/**
 * 评论实体类
 * <p>
 * 记录用户对歌曲/歌单的评论信息
 * </p>
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("comment")
public class Comment {
    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Integer id;

    /**
     * 用户ID
     */
    @TableField("user_id")
    private Integer userId;

    /**
     * 歌曲ID（当评论对象为歌曲时）
     */
    @TableField("song_id")
    private Integer songId;

    /**
     * 歌单ID（当评论对象为歌单时）
     */
    @TableField("song_list_id")
    private Integer songListId;

    /**
     * 评论内容
     */
    @TableField("content")
    private String content;

    /**
     * 创建时间（自动填充）
     */
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createTime;

    /**
     * 评论类型：0-歌曲评论，1-歌单评论
     */
    @TableField("type")
    private Integer type;

    /**
     * 点赞数
     */
    @TableField("up")
    private Integer up;
}
