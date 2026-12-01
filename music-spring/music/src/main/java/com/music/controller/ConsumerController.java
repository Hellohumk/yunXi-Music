package com.music.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.music.common.ErrorMessage;
import com.music.common.FatalMessage;
import com.music.common.SuccessMessage;
import com.music.common.WarningMessage;
import com.music.constant.Constants;
import com.music.entity.Consumer;
import com.music.service.IConsumerService;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.jdbc.Null;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import javax.annotation.Resource;
import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;


@Slf4j
@RestController
@RequestMapping("/user")
public class ConsumerController {
    @Resource
    private IConsumerService consumerService;

    @Configuration
    public static class MyPicConfig implements WebMvcConfigurer {
        @Override
        public void addResourceHandlers(ResourceHandlerRegistry registry) {
            registry.addResourceHandler("/img/avatorImages/**")
                    .addResourceLocations(Constants.AVATOR_IMAGES_PATH);
        }
    }

    @PostMapping("/add")
    public Object addUser(@RequestBody Consumer consumer) {
        log.info("添加用户信息：{}", consumer);

        // 首先查询用户，如果存在则无需添加
        QueryWrapper<Consumer> queryWrapper = new QueryWrapper<>();
        Consumer existingConsumer = consumerService.getOne(queryWrapper.eq("username", consumer.getUsername()));
        if (existingConsumer != null) {
            return new WarningMessage("用户已注册").getMessage();
        }
        // 不存在，则添加用户信息
        try {
            consumer.setCreateTime(LocalDateTime.now());
            consumer.setUpdateTime(LocalDateTime.now());
            consumerService.save(consumer);
        } catch (Exception e) {
            return new FatalMessage("注册失败").getMessage();
        }
        return new SuccessMessage<Void>("注册成功").getMessage();
    }

    @PostMapping("/login/status")
    public Object loginStatus(@RequestBody Consumer consumer) {
        String name = consumer.getUsername();
        String password = consumer.getPassword();
        Consumer res = consumerService.query().eq("username", name).eq("password", password).one();
        if (res!=null) {
            return new SuccessMessage<Consumer>("登录成功",res).getMessage();
        } else {
            return new FatalMessage("用户名或密码错误").getMessage();
        }
    }

    //个人主页
    @GetMapping("/detail")
    public Object detail(@RequestParam("id") Integer id) {
        log.info("查询用户信息");
        Consumer consumer = consumerService.query().eq("id", id).one();
        return new SuccessMessage<Consumer>("查询成功",consumer).getMessage();
    }

    //返回所有用户，管理员端口
    @GetMapping()
    public Object list() {
        List<Consumer> list=consumerService.query().list();
        return new SuccessMessage<List<Consumer>>("查询成功",list).getMessage();
    }

    //删除用户
    @GetMapping("/delete")
    public Object delete(@RequestParam("id") Integer id) {
        boolean res = consumerService.removeById(id);
        if(!res){
            return new ErrorMessage("删除失败").getMessage();
        }
        return new SuccessMessage<Null>("删除成功").getMessage();
    }

    //更新用户信息
    @PostMapping("/update")
    public Object update(@RequestBody Consumer consumer) {
        log.info("更新用户信息：{}", consumer);
        consumer.setUpdateTime(LocalDateTime.now());
        boolean res = consumerService.updateById(consumer);
        if(!res){
            return new ErrorMessage("更新失败").getMessage();
        }
        return new SuccessMessage<Null>("更新成功").getMessage();
    }

    //修改密码
    @PostMapping("/updatePassword")
    public Object updatePassword(@RequestBody Consumer consumer) {
        log.info("更新用户信息：{}", consumer);
        consumer.setUpdateTime(LocalDateTime.now());
        boolean res = consumerService.updateById(consumer);
        if(!res){
            return new ErrorMessage("密码修改失败").getMessage();
        }
        return new SuccessMessage<Null>("密码修改成功").getMessage();
    }

    //传头像,前端必须拿到才可以展现出来
    @PostMapping("/avatar/update")
    public Object updateAvatar(@RequestParam("id") Integer id, @RequestParam("file") MultipartFile file) throws IOException {
        log.info("更新头像的用户id：{}", id);
        //先查到用户在进行修改
        Consumer consumer = consumerService.query().eq("id", id).one();

        // 生成唯一的文件名，通过当前时间戳与原始文件名拼接，避免文件名重复
        String fileName = System.currentTimeMillis() + file.getOriginalFilename();
        // 构建存储头像文件的目录路径，使用项目路径、系统文件分隔符、img 目录和 avatorImages 目录进行拼接
        String filePath = Constants.PROJECT_PATH + System.getProperty("file.separator") + "img" + System.getProperty("file.separator") + "avatorImages";
        // 创建一个 File 对象，代表存储头像文件的目录
        File file1 = new File(filePath);
        // 检查该目录是否存在
        if (!file1.exists()) {
            // 若目录不存在，则尝试创建该目录
            file1.mkdir();
        }
        // 创建一个 File 对象，代表最终要保存的头像文件，将目录路径、系统文件分隔符和文件名拼接
        File dest = new File(filePath + System.getProperty("file.separator") + fileName);
        // 构建一个相对路径，用于后续将头像路径存储到用户信息中，方便前端访问
        String imgPath = "/img/avatorImages/" + fileName;

        if (consumer != null) {
            consumer.setUpdateTime(LocalDateTime.now());
            consumer.setAvator(imgPath);
            file.transferTo(dest);
            boolean res = consumerService.updateById(consumer);
            if(!res){
                return new ErrorMessage("头像修改失败").getMessage();
            }
            return new SuccessMessage<String>("头像修改成功",imgPath).getMessage();
        }
        else{
            return new ErrorMessage("用户不存在").getMessage();
        }
    }
}
