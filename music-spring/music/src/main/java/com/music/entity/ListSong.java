package com.music.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 歌单-歌曲关联实体类
 * <p>
 * 记录歌单与歌曲的多对多关联关系
 * </p>
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("list_song")
public class ListSong {
    /**
     * 主键ID，唯一标识一条歌单-歌曲关联记录
     */
    @TableId(type = IdType.AUTO)
    private Integer id;

    /**
     * 歌曲ID，关联到具体的歌曲
     */
    @TableField("song_id")
    private Integer songId;

    /**
     * 歌单ID，关联到具体的歌单
     */
    @TableField("song_list_id")
    private Integer songListId;
}
