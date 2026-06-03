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
     * 获取当前用户的关注列表
     */
    @GetMapping("/following")
    public Result<List<FollowUserDTO>> following() {
        Long userId = LoginInterceptor.LOGIN_USER.get();
        List<FollowUserDTO> list = followService.getFollowingList(userId, userId);
        return Result.success(list);
    }

    /**
     * 获取当前用户的粉丝列表
     */
    @GetMapping("/followers")
    public Result<List<FollowUserDTO>> followers() {
        Long userId = LoginInterceptor.LOGIN_USER.get();
        List<FollowUserDTO> list = followService.getFollowerList(userId, userId);
        return Result.success(list);
    }
}
