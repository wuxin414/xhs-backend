package com.xhs.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Follow {
    private Long id;
    private Long followerId;     // 关注者用户ID
    private Long followeeId;     // 被关注者用户ID
    private LocalDateTime createTime;
}
