package com.music.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Date;

/**
 * 歌曲信息实体类
 * <p>
 * 记录歌曲的基本信息和相关资源
 * </p>
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("song")
public class Song {
    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Integer id;

    /**
     * 歌手ID
     */
    @TableField("singer_id")
    private Integer singerId;

    /**
     * 歌曲名称
     */
    @TableField("name")
    private String name;

    /**
     * 歌曲介绍
     */
    @TableField("introduction")
    private String introduction;

    /**
     * 创建时间（自动填充）
     */
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 更新时间（自动填充）
     */
    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /**
     * 歌曲封面图片URL
     */
    @TableField("pic")
    private String pic;

    /**
     * 歌词
     */
    @TableField("lyric")
    private String lyric;

    /**
     * 歌曲文件URL
     */
    @TableField("url")
    private String url;
}
