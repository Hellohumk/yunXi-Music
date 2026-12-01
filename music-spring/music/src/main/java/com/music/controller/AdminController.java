package com.music.controller;

import com.music.common.ErrorMessage;
import com.music.common.SuccessMessage;

import com.music.service.IAdminService;
import org.apache.ibatis.jdbc.Null;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

@RestController
public class AdminController {
    @Resource
    private IAdminService adminService;

    // 判断是否登录成功
    @PostMapping("/admin/login/status")
    public Object loginStatus(HttpServletRequest req, HttpSession session) {

        String name = req.getParameter("name");
        String password = req.getParameter("password");

        boolean res = adminService.getAdminByNameAndPassword(name, password);
        if (res) {
            session.setAttribute("name", name);
            return new SuccessMessage<Null>("登录成功").getMessage();
        } else {
            return new ErrorMessage("用户名或密码错误").getMessage();
        }
    }
}
