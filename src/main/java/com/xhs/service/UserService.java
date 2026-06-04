package com.xhs.service;

import com.xhs.common.PageResult;
import com.xhs.entity.User;
import com.xhs.dto.UserLoginDTO;
import com.xhs.dto.UserRegisterDTO;
import com.xhs.dto.UserUpdateDTO;
import com.xhs.dto.UserStatsDTO;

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

    /**
     * 更新用户资料（昵称、简介）
     */
    void updateProfile(Long userId, UserUpdateDTO dto);

    /**
     * 获取用户统计数据（关注、粉丝、获赞）
     */
    UserStatsDTO getUserStats(Long userId);

    /**
     * 根据用户ID获取公开信息（查看他人主页用，隐藏密码等敏感信息）
     */
    User getUserById(Long userId);

    /**
     * 搜索用户：根据昵称或用户名模糊匹配，分页返回
     */
    PageResult<User> searchUsers(String keyword, int page, int size);
}