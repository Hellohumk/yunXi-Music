package com.music.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.music.entity.Admin;

public interface IAdminService extends IService<Admin> {
    boolean getAdminByNameAndPassword(String name, String password);
}
