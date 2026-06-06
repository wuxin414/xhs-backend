package com.xhs.controller;

import com.xhs.common.PageResult;
import com.xhs.common.Result;
import com.xhs.common.util.JwtUtil;
import com.xhs.dto.UserLoginDTO;
import com.xhs.dto.UserRegisterDTO;
import com.xhs.dto.UserUpdateDTO;
import com.xhs.dto.UserStatsDTO;
import com.xhs.entity.User;
import com.xhs.service.FileService;
import com.xhs.service.SettingsService;
import com.xhs.service.UserService;
import com.xhs.interceptor.LoginInterceptor;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final FileService fileService;
    private final SettingsService settingsService;
    private final JwtUtil jwtUtil;

    /**
     * 注册接口
     */
    @PostMapping("/register")
    public Result<Void> register(@RequestBody UserRegisterDTO dto) {
        userService.register(dto);
        return Result.success();
    }

    /**
     * 登录接口
     */
    @PostMapping("/login")
    public Result<String> login(@RequestBody UserLoginDTO dto, HttpServletRequest request) {
        String token = userService.login(dto);

        // 登录成功后自动记录设备
        try {
            Long userId = jwtUtil.getUserId(token);
            String userAgent = request.getHeader("User-Agent");
            String deviceName = parseDeviceName(userAgent);
            String loginIp = request.getRemoteAddr();

            settingsService.recordLogin(userId, deviceName, userAgent, loginIp);
        } catch (Exception ignored) {
            // 设备记录失败不影响登录
        }

        return Result.success(token);
    }

    /** 从User-Agent解析设备名称 */
    private String parseDeviceName(String userAgent) {
        if (userAgent == null || userAgent.isEmpty()) return "未知设备";
        String ua = userAgent.toLowerCase();
        if (ua.contains("iphone") || ua.contains("ipad")) return "Apple iPhone";
        if (ua.contains("android")) return "Android 手机";
        if (ua.contains("windows nt")) return "Windows PC";
        if (ua.contains("mac os")) return "Mac 电脑";
        if (ua.contains("linux")) return "Linux PC";
        // 截取前50字符作为兜底
        return userAgent.length() > 50 ? userAgent.substring(0, 50) : userAgent;
    }

    /**
     * 获取当前登录用户信息
     */
    @GetMapping("/info")
    public Result<User> info() {
        User user = userService.getCurrentUser();
        return Result.success(user);
    }

    /**
     * 根据用户ID获取公开信息（查看他人主页用）
     */
    @GetMapping("/info/{userId}")
    public Result<User> infoById(@PathVariable Long userId) {
        User user = userService.getUserById(userId);
        return Result.success(user);
    }

    /**
     * 获取某用户的统计数据（关注、粉丝、获赞）
     */
    @GetMapping("/stats/{userId}")
    public Result<UserStatsDTO> statsById(@PathVariable Long userId) {
        UserStatsDTO stats = userService.getUserStats(userId);
        return Result.success(stats);
    }

    /**
     * 上传头像
     */
    @PostMapping("/avatar")
    public Result<String> uploadAvatar(@RequestParam("file") MultipartFile file) {
        // 1. 上传图片文件
        String avatarUrl = fileService.uploadImage(file);
        // 2. 更新用户头像字段
        Long userId = LoginInterceptor.LOGIN_USER.get();
        userService.updateAvatar(userId, avatarUrl);
        return Result.success(avatarUrl);
    }

    /**
     * 更新用户资料（昵称、简介）
     */
    @PutMapping("/profile")
    public Result<Void> updateProfile(@RequestBody UserUpdateDTO dto) {
        Long userId = LoginInterceptor.LOGIN_USER.get();
        userService.updateProfile(userId, dto);
        return Result.success();
    }

    /**
     * 获取用户统计数据（关注、粉丝、获赞）
     */
    @GetMapping("/stats")
    public Result<UserStatsDTO> stats() {
        Long userId = LoginInterceptor.LOGIN_USER.get();
        UserStatsDTO stats = userService.getUserStats(userId);
        return Result.success(stats);
    }

    /**
     * 搜索用户：根据昵称或用户名模糊匹配
     */
    @GetMapping("/search")
    public Result<PageResult<User>> search(@RequestParam String keyword,
                                           @RequestParam(defaultValue = "1") int page,
                                           @RequestParam(defaultValue = "10") int size) {
        PageResult<User> pageResult = userService.searchUsers(keyword, page, size);
        return Result.success(pageResult);
    }
}