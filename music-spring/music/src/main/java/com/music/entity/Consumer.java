package com.music.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Date;

/**
 * 用户信息实体类
 * <p>
 * 存储平台用户的基本信息
 * </p>
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("consumer")
public class Consumer {
    /**
     * 用户ID（主键）
     */
    @TableId(type = IdType.AUTO)
    private Integer id;

    /**
     * 用户名（唯一）
     */
    @TableField("username")
    private String username;

    /**
     * 密码（加密存储）
     */
    @TableField("password")
    private String password;

    /**
     * 性别：0-未知，1-男
     */
    @TableField("sex")
    private Integer sex;

    /**
     * 手机号码
     */
    @TableField("phone_num")
    private String phoneNum;

    /**
     * 电子邮箱
     */
    @TableField("email")
    private String email;

    /**
     * 出生日期
     */
    @TableField("birth")
    private String birth;

    /**
     * 个人简介
     */
    @TableField("introduction")
    private String introduction;

    /**
     * 头像URL
     */
    @TableField("avator")
    private String avator;

    @TableField("location")
    private String location;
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
}
