package com.blog.blogsystem.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.blog.blogsystem.entity.User;
import com.blog.blogsystem.exception.BusinessException;
import com.blog.blogsystem.mapper.UserMapper;
import com.blog.blogsystem.service.UserService;
import com.blog.blogsystem.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    @Autowired
    private JwtUtil jwtUtil;

    private String md5(String str) {
        return DigestUtils.md5DigestAsHex(str.getBytes());
    }

    @Override
    public String login(String username, String password) {
        User user = this.getOne(new QueryWrapper<User>().eq("username", username));
        if (user == null) {
            throw new BusinessException("用户名不存在");
        }
        if (!user.getPassword().equals(md5(password))) {
            throw new BusinessException("密码错误");
        }
        return jwtUtil.generateToken(user.getId(), user.getUsername());
    }
}