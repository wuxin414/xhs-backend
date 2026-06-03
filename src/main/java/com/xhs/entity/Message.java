package com.xhs.entity;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 私信消息实体
 * 两个用户之间的对话记录
 */
@Data
public class Message {
    private Long id;
    private Long senderId;       // 发送者用户ID
    private Long receiverId;     // 接收者用户ID
    private String content;      // 消息内容
    private Integer isRead;      // 是否已读: 0=未读, 1=已读
    private Integer status;      // 状态: 0=正常, 1=已撤回
    private LocalDateTime createTime;
}
