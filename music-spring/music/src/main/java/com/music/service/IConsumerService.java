package com.music.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.music.entity.Consumer;

public interface IConsumerService extends IService<Consumer> {

    boolean getByNameAndPassword(String name, String password);
}
