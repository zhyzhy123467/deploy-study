package com.example.blogsystem.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.blogsystem.dto.LoginRequest;
import com.example.blogsystem.dto.RegisterRequest;
import com.example.blogsystem.entity.User;
import com.example.blogsystem.vo.LoginVO;
import com.example.blogsystem.vo.UserVO;

public interface UserService extends IService<User> {

    UserVO register(RegisterRequest request);

    LoginVO login(LoginRequest request);
}
