package com.xhs.controller;

import com.xhs.common.Result;
import com.xhs.dto.FollowStatusDTO;
import com.xhs.dto.FollowUserDTO;
import com.xhs.interceptor.LoginInterceptor;
import com.xhs.service.FollowService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/follow")
@RequiredArgsConstructor
public class FollowController {

    private final FollowService followService;

    /**
     * 关注/取消关注（toggle）
     */
    @PostMapping("/toggle/{targetUserId}")
    public Result<FollowStatusDTO> toggle(@PathVariable Long targetUserId) {
        Long userId = LoginInterceptor.LOGIN_USER.get();
        FollowStatusDTO result = followService.toggle(userId, targetUserId);
        return Result.success(result);
    }

    /**
     * 查询是否已关注某用户
     */
    @GetMapping("/status/{targetUserId}")
    public Result<FollowStatusDTO> status(@PathVariable Long targetUserId) {
        Long userId = LoginInterceptor.LOGIN_USER.get();
        FollowStatusDTO result = followService.status(userId, targetUserId);
        return Result.success(result);
    }

    /**
     * 获取用户的关注列表（不传 userId 则查当前登录用户）
     */
    @GetMapping("/following")
    public Result<List<FollowUserDTO>> following(@RequestParam(required = false) Long userId) {
        Long currentUserId = LoginInterceptor.LOGIN_USER.get();
        if (userId == null) userId = currentUserId;
        List<FollowUserDTO> list = followService.getFollowingList(userId, currentUserId);
        return Result.success(list);
    }

    /**
     * 获取用户的粉丝列表（不传 userId 则查当前登录用户）
     */
    @GetMapping("/followers")
    public Result<List<FollowUserDTO>> followers(@RequestParam(required = false) Long userId) {
        Long currentUserId = LoginInterceptor.LOGIN_USER.get();
        if (userId == null) userId = currentUserId;
        List<FollowUserDTO> list = followService.getFollowerList(userId, currentUserId);
        return Result.success(list);
    }
}
