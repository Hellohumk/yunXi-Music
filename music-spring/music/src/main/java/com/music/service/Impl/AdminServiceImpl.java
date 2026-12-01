package com.music.service.Impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.music.entity.Admin;
import com.music.mapper.AdminMapper;
import com.music.service.IAdminService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

@Slf4j
@Service
public class AdminServiceImpl extends ServiceImpl<AdminMapper,Admin> implements IAdminService {

    @Resource
    private AdminMapper adminMapper;

    public boolean getAdminByNameAndPassword(String name, String password) {
        Admin admin = adminMapper.getAdminByNameAndPassword(name, password);
        return admin != null;
    }
}
