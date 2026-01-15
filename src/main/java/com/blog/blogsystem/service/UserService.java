package com.blog.blogsystem.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.blog.blogsystem.entity.User;

public interface UserService extends IService<User> {
    // 用户登录
    String login(String username, String password);
}