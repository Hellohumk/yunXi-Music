package com.music.controller;

import com.baomidou.mybatisplus.extension.conditions.query.QueryChainWrapper;
import com.music.common.ErrorMessage;
import com.music.common.FatalMessage;
import com.music.common.SuccessMessage;
import com.music.constant.Constants;
import com.music.entity.Song;
import com.music.service.ISongServie;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.jdbc.Null;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.web.servlet.MultipartConfigFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.unit.DataSize;
import org.springframework.util.unit.DataUnit;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import javax.servlet.MultipartConfigElement;
import javax.servlet.http.HttpServletRequest;
import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/song")
public class SongController {

    @Autowired
    private ISongServie songServie;

    @Bean
    public MultipartConfigElement multipartConfigElement() {
        MultipartConfigFactory factory = new MultipartConfigFactory();
        // 文件最大10M,DataUnit提供5中类型B,KB,MB,GB,TB
        factory.setMaxFileSize(DataSize.of(20, DataUnit.MEGABYTES));
        // 设置总上传数据总大小10M
        factory.setMaxRequestSize(DataSize.of(20, DataUnit.MEGABYTES));
        return factory.createMultipartConfig();
    }

    @Configuration
    public static class MyPicConfig implements WebMvcConfigurer {
        @Override
        public void addResourceHandlers(ResourceHandlerRegistry registry) {
            registry.addResourceHandler("/img/songPic/**")
                    .addResourceLocations(Constants.SONG_PIC_PATH);
            registry.addResourceHandler("/song/**")
                    .addResourceLocations(Constants.SONG_PATH);
        }
    }
    //获取所有歌曲
    @GetMapping
    public Object getSong() {
        log.info("获取所有歌曲");
        List<Song> songs = songServie.list();
        if (songs!= null) {
            return new SuccessMessage<List<Song>>("获取成功", songs).getMessage();
        }
        return new ErrorMessage("获取失败").getMessage();
    }
    // 添加歌曲
    @PostMapping("/add")
    public Object addSong(HttpServletRequest req, @RequestParam("file") MultipartFile mpfile) {
        log.info("添加歌曲");
        String singer_id = req.getParameter("singerId").trim();
        String name = req.getParameter("name").trim();
        String introduction = req.getParameter("introduction").trim();
        String pic = "/img/songPic/tubiao.jpg";
        String lyric = req.getParameter("lyric").trim();

        String fileName = mpfile.getOriginalFilename();
        String filePath = System.getProperty("user.dir") + System.getProperty("file.separator") + "song";
        File file1 = new File(filePath);
        if (!file1.exists()) {
            file1.mkdir();
        }

        File dest = new File(filePath + System.getProperty("file.separator") + fileName);
        String storeUrlPath = "/song/" + fileName;
        try {
            mpfile.transferTo(dest);
            Song song = new Song();
            song.setSingerId(Integer.parseInt(singer_id));
            song.setName(name);
            song.setIntroduction(introduction);
            song.setCreateTime(LocalDateTime.now());
            song.setUpdateTime(LocalDateTime.now());
            song.setPic(pic);
            song.setLyric(lyric);
            song.setUrl(storeUrlPath);
            boolean res = songServie.save(song);
            if (res) {
                return new SuccessMessage<String>("上传成功", storeUrlPath).getMessage();
            } else {
                return new ErrorMessage("上传失败").getMessage();
            }
        } catch (IOException e) {
            return new FatalMessage("上传失败,已经有这个歌曲歌手错误").getMessage();
        }
    }



    //查询指定id的歌曲
    @GetMapping("/detail")
    public Object detail(@RequestParam("id") Integer id) {
        log.info("查询歌曲");
        Song song = songServie.query().eq("id", id).one();
        if (song == null) {
            return new ErrorMessage("查询歌曲失败").getMessage();
        }
        return new SuccessMessage<Song>("查询歌曲成功", song).getMessage();
    }
    //查询歌手的歌曲
    @GetMapping("/singer/detail")
    public Object singerDetail(@RequestParam("singerId") Integer singerId) {
        log.info("查询歌手的歌曲");
        List<Song> songs = songServie.query().eq("singer_id", singerId).list();
        if (songs == null) {
            return new ErrorMessage("查询歌曲失败").getMessage();
        }
        return new SuccessMessage<List<Song>>("查询歌曲成功", songs).getMessage();
    }

    @GetMapping("/singerName/detail")
    public Object getSongOfSingerName(@RequestParam("name") String keywords) {
        log.info("按照歌手名字查询歌曲");
        List<Song> singerlists = songServie.query().like("name", keywords).list();
        if (singerlists == null) {
            return new ErrorMessage("查询歌曲失败").getMessage();
        }
        return new SuccessMessage<List<Song>>("查询成功", singerlists).getMessage();
    }

    //更新歌曲信息
    @PostMapping("/update")
    public Object update(@RequestBody Song song) {
        log.info("更新歌曲信息：{}", song);
        song.setUpdateTime(LocalDateTime.now());
        boolean res = songServie.updateById(song);
        if(res){
            return new SuccessMessage<Null>("更新成功").getMessage();
        }
        return new ErrorMessage("更新失败").getMessage();
    }

    @PostMapping("/url/update")
    public Object updateUrl(@RequestParam("id") Integer id, @RequestParam("file") MultipartFile urlFile) {
        log.info("更新url");
        String fileName = urlFile.getOriginalFilename();
        String filePath = System.getProperty("user.dir") + System.getProperty("file.separator") + "song";
        File file1 = new File(filePath);
        if (!file1.exists()) {
            file1.mkdir();
        }

        File dest = new File(filePath + System.getProperty("file.separator") + fileName);
        String storeUrlPath = "/song/" + fileName;
        try {
            urlFile.transferTo(dest);
            Song song = new Song();
            song.setId(id);
            song.setUrl(storeUrlPath);
            songServie.updateById(song);
            boolean res = songServie.updateById(song);
            if (res) {
                return new SuccessMessage<String>("更新成功", storeUrlPath).getMessage();
            } else {
                return new ErrorMessage("更新失败").getMessage();
            }
        } catch (IOException e) {
            return new FatalMessage("更新失败" + e.getMessage()).getMessage();
        }
    }

    //更新图片
    @PostMapping("/img/update")
    public Object updateSongPic(@RequestParam("file") MultipartFile urlFile, @RequestParam("id") int id) {
        String fileName = System.currentTimeMillis() + urlFile.getOriginalFilename();
        String filePath = System.getProperty("user.dir") + System.getProperty("file.separator") + "img" + System.getProperty("file.separator") + "songPic";
        File file1 = new File(filePath);
        if (!file1.exists()) {
            file1.mkdir();
        }

        File dest = new File(filePath + System.getProperty("file.separator") + fileName);
        String storeUrlPath = "/img/songPic/" + fileName;
        try {
            urlFile.transferTo(dest);
            Song song = new Song();
            song.setId(id);
            song.setPic(storeUrlPath);
            song.setUpdateTime(LocalDateTime.now());
            boolean res =songServie.updateById(song);
            if (res) {
                return new SuccessMessage<String>("上传成功", storeUrlPath).getMessage();
            } else {
                return new ErrorMessage("上传失败").getMessage();
            }
        } catch (IOException e) {
            return new FatalMessage("上传失败" + e.getMessage()).getMessage();
        }
    }

    //删除歌曲
    @GetMapping("/delete")
    public Object deleteSong(@RequestParam("id") Integer id) {
        log.info("删除歌曲");
        boolean res = songServie.removeById(id);
        if (res) {
            return new SuccessMessage<Null>("删除成功").getMessage();
        } else {
            return new ErrorMessage("删除失败").getMessage();
        }
    }
}
