package com.xhs.entity;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 通知实体
 * 类型: 1=赞和收藏(点赞+收藏), 2=新增关注, 3=评论和@
 */
@Data
public class Notification {
    private Long id;
    /** 通知类型: 1=赞和收藏, 2=新增关注, 3=评论和@ */
    private Integer type;
    /** 触发通知的用户ID（谁点了赞/关注/评论） */
    private Long senderId;
    /** 接收通知的用户ID */
    private Long receiverId;
    /** 关联目标ID（笔记ID 或 评论ID，可为空） */
    private Long targetId;
    /** 通知摘要文字 */
    private String content;
    /** 是否已读: 0=未读, 1=已读 */
    private Integer isRead;
    /** 创建时间 */
    private LocalDateTime createTime;
}
