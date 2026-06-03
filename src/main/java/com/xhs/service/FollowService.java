package com.xhs.service;

import com.xhs.dto.FollowStatusDTO;
import com.xhs.dto.FollowUserDTO;

import java.util.List;

public interface FollowService {

    /**
     * 关注/取消关注（toggle）
     */
    FollowStatusDTO toggle(Long userId, Long targetUserId);

    /**
     * 查询是否已关注某用户
     */
    FollowStatusDTO status(Long userId, Long targetUserId);

    /**
     * 获取关注列表（含用户信息）
     */
    List<FollowUserDTO> getFollowingList(Long userId, Long currentUserId);

    /**
     * 获取粉丝列表（含用户信息）
     */
    List<FollowUserDTO> getFollowerList(Long userId, Long currentUserId);
}
