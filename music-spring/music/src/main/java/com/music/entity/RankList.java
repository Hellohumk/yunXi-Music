package com.music.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 歌单评分实体类
 * <p>
 * 记录用户对歌单的评分信息
 * </p>
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("rank_list")
public class RankList {
    /**
     * 主键ID，唯一标识一条评分记录
     */
    @TableId(type = IdType.AUTO)
    private Integer id;

    /**
     * 歌单ID，关联到具体的歌单
     */
    @TableField("songListId")
    private Integer songListId;

    /**
     * 用户ID，关联到进行评分的用户
     */
    @TableField("consumerId")
    private Integer consumerId;

    /**
     * 评分分数，范围0-10
     */
    @TableField("score")
    private Integer score;
}
