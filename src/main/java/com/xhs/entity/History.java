package com.xhs.entity;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 浏览记录实体
 */
@Data
public class History {
    private Long id;
    private Long userId;       // 浏览者用户ID
    private Long noteId;       // 被浏览的笔记ID
    private LocalDateTime createTime;   // 首次浏览时间
    private LocalDateTime updateTime;   // 最近一次浏览时间（重复浏览时更新）
}
