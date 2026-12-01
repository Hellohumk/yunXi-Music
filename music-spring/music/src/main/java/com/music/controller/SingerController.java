package com.music.controller;

import com.music.common.ErrorMessage;
import com.music.common.FatalMessage;
import com.music.common.SuccessMessage;
import com.music.constant.Constants;
import com.music.entity.Singer;
import com.music.entity.SongList;
import com.music.service.ISingerService;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.jdbc.Null;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.io.File;
import java.io.IOException;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/singer")
public class SingerController {
    @Autowired
    private ISingerService singerService;

    @Configuration
    public static class MyPicConfig implements WebMvcConfigurer {
        @Override
        public void addResourceHandlers(ResourceHandlerRegistry registry) {
            registry.addResourceHandler("/img/singerPic/**")
                    .addResourceLocations(Constants.SINGER_PIC_PATH);
        }
    }

    @GetMapping
    public Object getSingerList() {
        log.info("查询歌手页面");
        List<Singer> list=singerService.list();
        return new SuccessMessage<List<Singer>>("查询成功",list).getMessage();
    }

    //根据性别查询歌手
    @GetMapping("/sex/detail")
    public Object getSingerDetailBySex(@RequestParam("sex") Integer sex) {
        log.info("根据sex查询：{}",sex);
        List<Singer> list=singerService.query().eq("sex",sex).list();
        if(list!=null){
            return new SuccessMessage<List<Singer>>("查询成功",list).getMessage();
        }
        return new ErrorMessage("查询实训失败").getMessage();
    }

    @PostMapping("/add")
    public Object addSinger(@RequestBody Singer singer) {
        log.info("添加歌手：{}",singer);
        //判断当前歌手是否存在,只能根据id查询
        Singer exitSinger=singerService.query().eq("id", singer.getId()).one();
        if(exitSinger!=null){
            return new ErrorMessage("歌手已经存在").getMessage();
        }
        singerService.save(singer);
        return new SuccessMessage<Null>("歌手存储成功").getMessage();
    }

    @PostMapping("/update")
    public Object updateSinger(@RequestBody Singer singer) {
        log.info("更新歌手：{}",singer);
        //直接更新
        boolean update = singerService.updateById(singer);
        if(update){
            return new SuccessMessage<Null>("歌手更新成功").getMessage();
        }
        return new ErrorMessage("歌手更新失败").getMessage();
    }

    @PostMapping("/avatar/update")
    public Object updateSingerPic(@RequestParam("file") MultipartFile avatorFile, @RequestParam("id") int id) {
        String fileName = System.currentTimeMillis() + avatorFile.getOriginalFilename();
        String filePath = System.getProperty("user.dir") + System.getProperty("file.separator") + "img"
                + System.getProperty("file.separator") + "singerPic";
        File file1 = new File(filePath);
        if (!file1.exists()) {
            file1.mkdir();
        }
        File dest = new File(filePath + System.getProperty("file.separator") + fileName);
        String imgPath = "/img/singerPic/" + fileName;
        try {
            avatorFile.transferTo(dest);
            Singer singer = new Singer();
            singer.setId(id);
            singer.setPic(imgPath);
            boolean res = singerService.updateById(singer);
            if (res) {
                return new SuccessMessage<String>("上传成功", imgPath).getMessage();
            } else {
                return new ErrorMessage("上传失败").getMessage();
            }
        } catch (IOException e) {
            return new FatalMessage("上传失败" + e.getMessage()).getMessage();
        }
    }
    //删除歌手
    @GetMapping("/delete")
    public Object deleteSingerById(@RequestParam("id") Integer id) {
        log.info("删除歌手：{}",id);
        //如果存在歌手再删除
        Singer exitSinger=singerService.query().eq("id", id).one();
        if(exitSinger!=null){
            boolean res = singerService.removeById(id);
            if (res) {
                return new SuccessMessage<Null>("删除成功").getMessage();
            }
        }
        return new ErrorMessage("删除失败").getMessage();
    }
}

