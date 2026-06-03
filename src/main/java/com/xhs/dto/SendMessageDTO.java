package com.xhs.dto;

import lombok.Data;

/**
 * 发送消息请求
 */
@Data
public class SendMessageDTO {
    private Long receiverId;
    private String content;
}
