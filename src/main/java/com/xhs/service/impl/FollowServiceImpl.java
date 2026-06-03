package com.xhs.service.impl;

import com.xhs.dto.FollowStatusDTO;
import com.xhs.dto.FollowUserDTO;
import com.xhs.entity.Follow;
import com.xhs.mapper.FollowMapper;
import com.xhs.service.FollowService;
import com.xhs.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class FollowServiceImpl implements FollowService {

    private final FollowMapper followMapper;
    private final NotificationService notificationService;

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

            // 通知被关注者：有人关注了你
            notificationService.createNotification(2, userId, targetUserId, null,
                    "关注了你");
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

    /**
     * 获取关注列表（含用户信息 + 是否互关）
     */
    @Override
    public List<FollowUserDTO> getFollowingList(Long userId, Long currentUserId) {
        return followMapper.selectFollowingWithUser(userId, currentUserId);
    }

    /**
     * 获取粉丝列表（含用户信息 + 是否互关）
     */
    @Override
    public List<FollowUserDTO> getFollowerList(Long userId, Long currentUserId) {
        return followMapper.selectFollowersWithUser(userId, currentUserId);
    }
}
