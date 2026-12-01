package com.music.controller;

import com.music.common.ErrorMessage;
import com.music.common.FatalMessage;
import com.music.common.SuccessMessage;
import com.music.constant.Constants;
import com.music.entity.SongList;
import com.music.service.ISongListService;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.jdbc.Null;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@Slf4j
@RequestMapping("/songList")
public class SongListController {

    @Resource
    private ISongListService songListService;

    @Configuration
    public static class MyPicConfig implements WebMvcConfigurer {
        @Override
        public void addResourceHandlers(ResourceHandlerRegistry registry) {
            registry.addResourceHandler("/img/songListPic/**")
                    .addResourceLocations(Constants.SONGLIST_PIC_PATH);
        }
    }

    //返回所有的歌单信息
    @GetMapping
    public Object getSongList() {
        log.info("查询歌单页面");
        List<SongList> list=songListService.list();
        return new SuccessMessage<List<SongList>>("查询成功",list).getMessage();
    }

    //todo 添加歌单，管理端
    @PostMapping("/add")
    public Object addSongList(@RequestBody SongList songList) {
        log.info("添加歌单：{}",songList);
        //判断当前歌单是否存在,只能根据id查询
        SongList exitList=songListService.query().eq("title", songList.getTitle()).one();
        if(exitList!=null){
            return new ErrorMessage("歌单已经存在").getMessage();
        }
        boolean save = songListService.save(songList);
        if(save){
            return new SuccessMessage("歌单存储成功").getMessage();
        }
        return new ErrorMessage("歌单存储失败").getMessage();
    }

    //获取歌单类型,传过来的是String,歌单类型的查询
    @GetMapping("/style/detail")
    public Object getSongListStyleDetail(@RequestParam("style") String style) {
        log.info("查询歌单类型");
        List<SongList> list=songListService.query().eq("style", style).list();
        if(list==null||list.size()==0){
            return new ErrorMessage("查询失败").getMessage();
        }
        return new SuccessMessage<List<SongList>>("查询成功",list).getMessage();
    }

    //返回标题包含文字的歌单
    @GetMapping("/likeTitle/detail")
    public Object getSongListLikeTitle(@RequestParam("keywords") String keywords) {
        log.info("根据关键词：{}查询歌单",keywords);
        List<SongList> list=songListService.query().like("title", keywords).list();
        if(list==null){
            return new ErrorMessage("查询失败").getMessage();
        }
        return new SuccessMessage<List<SongList>>("查询成功",list).getMessage();
    }

    @PostMapping("/update")
    public Object updateSongListMsg(@RequestBody SongList songList) {
        log.info("更新歌单信息：{}", songList);
        //songList.setUpdateTime(LocalDateTime.now());
        boolean res = songListService.updateById(songList);
        if (res) {
            return new SuccessMessage<Null>("修改成功").getMessage();
        } else {
            return new ErrorMessage("修改失败").getMessage();
        }
    }

    // 更新歌单图片
    @PostMapping("/img/update")
    public Object updateSongListPic(@RequestParam("file") MultipartFile avatorFile, @RequestParam("id") int id) {
        String fileName = System.currentTimeMillis() + avatorFile.getOriginalFilename();
        String filePath = System.getProperty("user.dir") + System.getProperty("file.separator") + "img" + System.getProperty("file.separator") + "songListPic";
        File file1 = new File(filePath);
        if (!file1.exists()) {
            file1.mkdir();
        }

        File dest = new File(filePath + System.getProperty("file.separator") + fileName);
        String imgPath = "/img/songListPic/" + fileName;
        try {
            avatorFile.transferTo(dest);
            SongList songList = new SongList();
            songList.setId(id);
            songList.setPic(imgPath);

            boolean res = songListService.updateById(songList);
            if (res) {
                return new SuccessMessage<String>("上传成功", imgPath).getMessage();
            } else {
                return new ErrorMessage("上传失败").getMessage();
            }
        } catch (IOException e) {
            return new FatalMessage("上传失败" + e.getMessage()).getMessage();
        }
    }

}
