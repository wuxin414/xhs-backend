package com.xhs.service;

import com.xhs.dto.ChatSessionDTO;
import com.xhs.dto.MessageDTO;
import com.xhs.dto.SendMessageDTO;

import java.util.List;

public interface MessageService {

    /** 发送一条私信 */
    MessageDTO send(Long userId, SendMessageDTO dto);

    /** 获取当前用户的会话列表 */
    List<ChatSessionDTO> getSessions(Long userId);

    /** 获取与某用户的聊天记录 */
    List<MessageDTO> getMessages(Long userId, Long partnerId, int page, int size);

    /** 标记与某用户的会话为已读 */
    void markAsRead(Long userId, Long partnerId);
}
