package com.music.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 歌手信息实体类
 * <p>
 * 记录歌手的基本信息和相关资料
 * </p>
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("singer")
public class Singer {
    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Integer id;

    /**
     * 歌手姓名
     */
    @TableField("name")
    private String name;

    /**
     * 性别：0-女，1-男
     */
    @TableField("sex")
    private Integer sex;

    /**
     * 头像图片URL
     */
    @TableField("pic")
    private String pic;

    /**
     * 出生日期
     */
    @TableField("birth")
    private Date birth;

    /**
     * 地区/国籍
     */
    @TableField("location")
    private String location;

    /**
     * 歌手简介
     */
    @TableField("introduction")
    private String introduction;
}
