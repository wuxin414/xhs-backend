package com.xhs.controller;

import com.xhs.common.Result;
import com.xhs.dto.FollowStatusDTO;
import com.xhs.interceptor.LoginInterceptor;
import com.xhs.service.FollowService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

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
}
