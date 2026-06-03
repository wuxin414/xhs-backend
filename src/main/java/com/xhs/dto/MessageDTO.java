package com.xhs.dto;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 消息传输对象
 */
@Data
public class MessageDTO {
    private Long id;
    private Long senderId;
    private Long receiverId;
    private String content;
    private Integer isRead;
    private Integer status;
    private String createTime;
    private LocalDateTime createTimeRaw;

    // 发送者信息
    private String senderNickname;
    private String senderAvatar;
}
