package com.xhs.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Favorite {
    private Long id;
    private Long userId;       // 收藏者用户ID
    private Long noteId;       // 被收藏的笔记ID
    private LocalDateTime createTime;
}
