package com.xhs.mapper;

import com.xhs.dto.NotificationDTO;
import com.xhs.entity.Notification;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface NotificationMapper {

    /** 插入一条通知 */
    int insert(Notification notification);

    /** 获取指定用户的某类型通知列表（按时间倒序） */
    List<NotificationDTO> selectByType(
            @Param("receiverId") Long receiverId,
            @Param("type") Integer type
    );

    /** 获取指定用户的所有通知列表（按时间倒序） */
    List<NotificationDTO> selectAll(@Param("receiverId") Long receiverId);

    /** 获取各分类未读数 */
    int countUnreadByType(
            @Param("receiverId") Long receiverId,
            @Param("type") Integer type
    );

    /** 将某类型通知全部标记为已读 */
    int markReadByType(
            @Param("receiverId") Long receiverId,
            @Param("type") Integer type
    );

    /** 将全部通知标记为已读 */
    int markAllRead(@Param("receiverId") Long receiverId);

    /** 检查是否存在相同的未读通知（type+sender+receiver+target+content 去重） */
    int existsByTypeSenderReceiver(
            @Param("type") Integer type,
            @Param("senderId") Long senderId,
            @Param("receiverId") Long receiverId,
            @Param("targetId") Long targetId,
            @Param("content") String content
    );
}
