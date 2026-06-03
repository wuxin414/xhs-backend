package com.xhs.dto;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 通知 DTO（含发送者用户信息）
 */
@Data
public class NotificationDTO {
    private Long id;
    /** 通知类型: 1=赞和收藏, 2=新增关注, 3=评论和@ */
    private Integer type;
    /** 触发者用户ID */
    private Long senderId;
    /** 触发者昵称 */
    private String senderNickname;
    /** 触发者头像 */
    private String senderAvatar;
    /** 关联目标ID */
    private Long targetId;
    /** 通知摘要 */
    private String content;
    /** 是否已读: 0=未读, 1=已读 */
    private Integer isRead;
    /** 创建时间 */
    private LocalDateTime createTime;
    /** 格式化后的时间描述 */
    private String timeDesc;
}
