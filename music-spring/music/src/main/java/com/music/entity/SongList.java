package com.music.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 歌单信息实体类
 * <p>
 * 记录歌单的基本信息和相关属性
 * </p>
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("song_list")
public class SongList {
    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Integer id;

    /**
     * 歌单标题
     */
    @TableField("title")
    private String title;

    /**
     * 歌单封面图片URL
     */
    @TableField("pic")
    private String pic;

    /**
     * 歌单简介
     */
    @TableField("introduction")
    private String introduction;

    /**
     * 歌单风格/分类
     */
    @TableField("style")
    private String style;


}
