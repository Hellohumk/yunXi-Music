package com.music.service.Impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.music.entity.Consumer;
import com.music.mapper.ConsumerMapper;
import com.music.service.IConsumerService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

@Service
@Slf4j
public class ConsumerServiceImpl extends ServiceImpl<ConsumerMapper, Consumer> implements IConsumerService {

    @Resource
    private ConsumerMapper consumerMapper;

    public boolean getByNameAndPassword(String name, String password){
        return consumerMapper.getByNameAndPassword(name, password);
    }
}
