package com.xhs.service;

import com.xhs.entity.User;
import com.xhs.dto.UserLoginDTO;
import com.xhs.dto.UserRegisterDTO;

public interface UserService {

    /**
     * 用户注册
     */
    void register(UserRegisterDTO dto);

    /**
     * 用户登录
     */
    String login(UserLoginDTO dto);

    /**
     * 获取当前登录用户信息
     */
    User getCurrentUser();

    /**
     * 更新用户头像
     */
    void updateAvatar(Long userId, String avatarUrl);
}