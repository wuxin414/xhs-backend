package com.xhs.mapper;

import com.xhs.dto.ChatSessionDTO;
import com.xhs.dto.MessageDTO;
import com.xhs.entity.Message;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface MessageMapper {

    /** 插入一条消息 */
    int insert(Message message);

    /** 获取两个用户之间的聊天记录 */
    List<MessageDTO> selectMessages(
            @Param("userId1") Long userId1,
            @Param("userId2") Long userId2,
            @Param("offset") int offset,
            @Param("size") int size
    );

    /** 将对方发给我的消息标记为已读 */
    int markAsRead(@Param("senderId") Long senderId, @Param("receiverId") Long receiverId);

    /** 获取当前用户的所有会话列表 */
    List<ChatSessionDTO> selectSessions(@Param("userId") Long userId);

    /** 获取某个会话的未读数 */
    int countUnread(@Param("userId") Long userId, @Param("partnerId") Long partnerId);
}
