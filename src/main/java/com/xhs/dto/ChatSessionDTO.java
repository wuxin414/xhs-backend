package com.xhs.dto;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 聊天会话DTO - 消息列表页用
 * 每个会话对应一个与我聊过天的用户
 */
@Data
public class ChatSessionDTO {
    private Long userId;             // 对方的用户ID
    private String nickname;         // 对方的昵称
    private String avatar;           // 对方的头像
    private String lastMessage;      // 最后一条消息内容
    private LocalDateTime lastTime;  // 最后消息时间
    private Integer unreadCount;     // 未读消息数
}
