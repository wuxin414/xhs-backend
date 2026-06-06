package com.xhs.service.impl;

import com.xhs.common.PageResult;
import com.xhs.common.enums.ResultCode;
import com.xhs.common.exception.BusinessException;
import com.xhs.dto.UserLoginDTO;
import com.xhs.dto.UserRegisterDTO;
import com.xhs.dto.UserUpdateDTO;
import com.xhs.dto.UserStatsDTO;
import com.xhs.entity.User;
import com.xhs.interceptor.LoginInterceptor;
import com.xhs.mapper.FollowMapper;
import com.xhs.mapper.NoteMapper;
import com.xhs.mapper.UserMapper;
import com.xhs.service.UserService;
import com.xhs.common.util.JwtUtil;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;
    private final NoteMapper noteMapper;
    private final FollowMapper followMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    /**
     * 注册：密码加密 + 账号唯一校验
     */
    @Override
    public void register(UserRegisterDTO dto) {
        // 1. 检查用户名是否已存在
        User exist = userMapper.selectByUsername(dto.getUsername());
        if (exist != null) {
            throw new BusinessException(ResultCode.USERNAME_EXIST);
        }

        // 2. 构建用户实体
        User user = new User();
        user.setUsername(dto.getUsername());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setNickname(dto.getNickname() != null && !dto.getNickname().isEmpty()
                ? dto.getNickname() : dto.getUsername());
        user.setCreateTime(LocalDateTime.now());
        user.setUpdateTime(LocalDateTime.now());

        // 3. 插入数据库
        userMapper.insert(user);
    }

    /**
     * 登录：校验账号密码 + 生成Token
     */
    @Override
    public String login(UserLoginDTO dto) {
        // 1. 查询用户
        User user = userMapper.selectByUsername(dto.getUsername());
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_EXIST);
        }

        // 2. 校验密码
        if (!passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
            throw new BusinessException(ResultCode.PASSWORD_ERROR);
        }

        // 3. 生成 JWT Token
        return jwtUtil.generateToken(user.getId(), user.getUsername());
    }

    /**
     * 获取当前登录用户信息
     */
    @Override
    public User getCurrentUser() {
        Long userId = LoginInterceptor.LOGIN_USER.get();
        return userMapper.selectById(userId);
    }

    /**
     * 更新用户头像
     */
    @Override
    public void updateAvatar(Long userId, String avatarUrl) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_EXIST);
        }
        user.setAvatar(avatarUrl);
        user.setUpdateTime(LocalDateTime.now());
        userMapper.update(user);
    }

    /**
     * 更新用户资料（昵称、简介）
     */
    @Override
    public void updateProfile(Long userId, UserUpdateDTO dto) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_EXIST);
        }
        if (dto.getNickname() != null && !dto.getNickname().trim().isEmpty()) {
            user.setNickname(dto.getNickname().trim());
        }
        if (dto.getBio() != null) {
            user.setBio(dto.getBio().trim());
        }
        user.setUpdateTime(LocalDateTime.now());
        userMapper.update(user);
    }

    /**
     * 获取用户统计数据（关注、粉丝、获赞）
     */
    @Override
    public UserStatsDTO getUserStats(Long userId) {
        UserStatsDTO stats = new UserStatsDTO();
        stats.setFollowingCount(followMapper.countFollowing(userId));
        stats.setFollowerCount(followMapper.countFollowers(userId));
        stats.setLikedCount(noteMapper.sumLikeCountByUserId(userId));
        return stats;
    }

    @Override
    public User getUserById(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_EXIST);
        }
        // 隐藏敏感信息
        user.setPassword(null);
        return user;
    }

    @Override
    public PageResult<User> searchUsers(String keyword, int page, int size) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return PageResult.build(0L, List.of());
        }
        PageHelper.startPage(page, size);
        List<User> list = userMapper.searchByKeyword(keyword.trim());
        // 隐藏密码
        list.forEach(u -> u.setPassword(null));
        PageInfo<User> pageInfo = new PageInfo<>(list);
        return PageResult.build(pageInfo.getTotal(), pageInfo.getList());
    }
}