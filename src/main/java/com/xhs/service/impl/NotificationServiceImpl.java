package com.xhs.service.impl;

import com.xhs.dto.NotificationDTO;
import com.xhs.dto.NotificationUnreadDTO;
import com.xhs.entity.Notification;
import com.xhs.mapper.NotificationMapper;
import com.xhs.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {

    private final NotificationMapper notificationMapper;

    /**
     * 创建一条通知
     * 如果已存在相同的未读通知（相同 type+sender+receiver+target），则不重复插入
     */
    @Override
    public void createNotification(Integer type, Long senderId, Long receiverId, Long targetId, String content) {
        // 不给自己发通知
        if (senderId.equals(receiverId)) {
            return;
        }

        // 检查是否已存在相同的未读通知，避免重复（type+sender+receiver+target+content 去重）
        if (notificationMapper.existsByTypeSenderReceiver(type, senderId, receiverId, targetId, content) > 0) {
            return;
        }

        Notification notification = new Notification();
        notification.setType(type);
        notification.setSenderId(senderId);
        notification.setReceiverId(receiverId);
        notification.setTargetId(targetId);
        notification.setContent(content);
        notification.setIsRead(0);
        notification.setCreateTime(LocalDateTime.now());
        notificationMapper.insert(notification);
    }

    /**
     * 获取指定类型的通知列表
     */
    @Override
    public List<NotificationDTO> getNotifications(Long userId, Integer type) {
        if (type == null || type == 0) {
            return notificationMapper.selectAll(userId);
        }
        return notificationMapper.selectByType(userId, type);
    }

    /**
     * 获取各分类未读数
     */
    @Override
    public NotificationUnreadDTO getUnreadCounts(Long userId) {
        NotificationUnreadDTO dto = new NotificationUnreadDTO();
        dto.setLikeCount(notificationMapper.countUnreadByType(userId, 1));
        dto.setFollowCount(notificationMapper.countUnreadByType(userId, 2));
        dto.setCommentCount(notificationMapper.countUnreadByType(userId, 3));
        dto.setTotalCount(dto.getLikeCount() + dto.getFollowCount() + dto.getCommentCount());
        return dto;
    }

    /**
     * 将指定类型通知标记为已读
     */
    @Override
    public void markReadByType(Long userId, Integer type) {
        notificationMapper.markReadByType(userId, type);
    }
}
