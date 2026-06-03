package com.xhs.dto;

import lombok.Data;

/**
 * 各分类未读通知数量
 */
@Data
public class NotificationUnreadDTO {
    /** 赞和收藏未读数 */
    private int likeCount;
    /** 新增关注未读数 */
    private int followCount;
    /** 评论和@未读数 */
    private int commentCount;
    /** 总未读数 */
    private int totalCount;
}
