package com.music.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Date;

/**
 * 用户收藏实体类
 * <p>
 * 记录用户收藏的歌曲/歌单信息
 * </p>
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("collect")
public class Collect {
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
     * 收藏类型：0-歌曲，1-歌单
     */
    private Integer type;

    /**
     * 歌曲ID
     */
    @TableField("song_id")
    private Integer songId;

    /**
     * 歌曲表单ID
     */
    @TableField("song_list_id")
    private Integer songListId;


    /**
     * 创建时间（自动填充）
     */
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
