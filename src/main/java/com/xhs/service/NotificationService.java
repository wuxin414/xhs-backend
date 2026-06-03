package com.xhs.service;

import com.xhs.dto.NotificationDTO;
import com.xhs.dto.NotificationUnreadDTO;

import java.util.List;

public interface NotificationService {

    /** 创建一条通知 */
    void createNotification(Integer type, Long senderId, Long receiverId, Long targetId, String content);

    /** 获取指定类型的通知列表 */
    List<NotificationDTO> getNotifications(Long userId, Integer type);

    /** 获取各分类未读数 */
    NotificationUnreadDTO getUnreadCounts(Long userId);

    /** 将指定类型通知标记为已读 */
    void markReadByType(Long userId, Integer type);
}
