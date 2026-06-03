package com.xhs.service;

import com.xhs.dto.FollowStatusDTO;

public interface FollowService {

    /**
     * 关注/取消关注（toggle）
     */
    FollowStatusDTO toggle(Long userId, Long targetUserId);

    /**
     * 查询是否已关注某用户
     */
    FollowStatusDTO status(Long userId, Long targetUserId);
}
