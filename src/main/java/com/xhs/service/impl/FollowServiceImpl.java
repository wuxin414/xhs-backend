package com.xhs.service.impl;

import com.xhs.dto.FollowStatusDTO;
import com.xhs.entity.Follow;
import com.xhs.mapper.FollowMapper;
import com.xhs.service.FollowService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class FollowServiceImpl implements FollowService {

    private final FollowMapper followMapper;

    /**
     * 关注/取消关注（toggle）
     */
    @Override
    public FollowStatusDTO toggle(Long userId, Long targetUserId) {
        // 不能关注自己
        if (userId.equals(targetUserId)) {
            FollowStatusDTO dto = new FollowStatusDTO();
            dto.setFollowed(false);
            return dto;
        }

        boolean followed = followMapper.exists(userId, targetUserId) > 0;
        if (followed) {
            // 已关注 -> 取消关注
            followMapper.delete(userId, targetUserId);
        } else {
            // 未关注 -> 关注
            Follow follow = new Follow();
            follow.setFollowerId(userId);
            follow.setFolloweeId(targetUserId);
            follow.setCreateTime(LocalDateTime.now());
            followMapper.insert(follow);
        }

        FollowStatusDTO dto = new FollowStatusDTO();
        dto.setFollowed(!followed);
        return dto;
    }

    /**
     * 查询是否已关注某用户
     */
    @Override
    public FollowStatusDTO status(Long userId, Long targetUserId) {
        FollowStatusDTO dto = new FollowStatusDTO();
        dto.setFollowed(followMapper.exists(userId, targetUserId) > 0);
        return dto;
    }
}
