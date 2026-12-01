package com.music.controller;

import com.music.common.ErrorMessage;

import com.music.common.SuccessMessage;
import com.music.entity.ListSong;
import com.music.service.IListSongService;

import com.music.service.RecommendService;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.jdbc.Null;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;

@RestController
@Slf4j
@RequestMapping("/listSong")
public class ListSongController {

    @Autowired
    private IListSongService listSongService;
    @Resource
    private RecommendService recommendService;

    // 给歌单添加歌曲
    @PostMapping("/add")
    public Object addListSong(@RequestBody ListSong listSong) {
        //list_songId,song_id.
        log.info("添加歌曲到歌单：{}", listSong);
        //查询歌曲是否存在于这个歌单
        ListSong exitListSong = listSongService.query().eq("song_list_id", listSong.getSongListId()).eq("song_id", listSong.getSongId()).one();
        if (exitListSong != null) {
            return new ErrorMessage("歌曲已经存在").getMessage();
        }
        boolean res = listSongService.save(listSong);
        if (res) {
            return new SuccessMessage<Null>("添加成功").getMessage();
        } else {
            return new ErrorMessage("添加失败").getMessage();
        }
    }

    // 删除歌单里的歌曲
    @GetMapping("/delete")
    public Object deleteListSong(HttpServletRequest req) {
        log.info("删除歌单歌曲");
        String songId = req.getParameter("songId");
        boolean res = listSongService.removeBySongId(songId);
        if (res) {
            return new SuccessMessage<Null>("删除成功").getMessage();
        } else {
            return new ErrorMessage("删除失败").getMessage();
        }
    }


    // 返回歌单里指定歌单 ID 的歌曲
    @GetMapping("/detail")
    public Object listSongOfSongId(@RequestParam("songListId") Integer songListId) {
        log.info("查询歌单歌曲:{}",songListId);
        //查询歌单里面的歌曲id
        List<ListSong> listSong = listSongService.query().eq("song_list_id", songListId).list();
        if (listSong != null) {
            return new SuccessMessage<List<ListSong>>("查询list成功", listSong).getMessage();
        }
        return new ErrorMessage("查询list失败").getMessage();
    }

    // 更新歌单里面的歌曲信息
    @PostMapping("/update")
    public Object updateListSongMsg(HttpServletRequest req) {
        String id = req.getParameter("id").trim();
        String song_id = req.getParameter("songId").trim();
        String song_list_id = req.getParameter("songListId").trim();

        ListSong listsong = new ListSong();
        listsong.setId(Integer.parseInt(id));
        listsong.setSongId(Integer.parseInt(song_id));
        listsong.setSongListId(Integer.parseInt(song_list_id));

        boolean res = listSongService.updateListSongMsg(listsong);
        if (res) {
            return new SuccessMessage<Null>("修改成功").getMessage();
        } else {
            return new ErrorMessage("修改失败").getMessage();
        }
    }

    //展示歌单内容
    @GetMapping()
    public Object getListSong(HttpServletRequest req) {
        return null;
    }
}
