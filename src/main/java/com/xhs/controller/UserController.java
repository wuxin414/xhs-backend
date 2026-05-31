package com.xhs.controller;

import com.xhs.common.Result;
import com.xhs.dto.UserLoginDTO;
import com.xhs.dto.UserRegisterDTO;
import com.xhs.entity.User;
import com.xhs.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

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
    public Result<String> login(@RequestBody UserLoginDTO dto) {
        String token = userService.login(dto);
        return Result.success(token);
    }

    /**
     * 获取当前登录用户信息
     */
    @GetMapping("/info")
    public Result<User> info() {
        User user = userService.getCurrentUser();
        return Result.success(user);
    }
}