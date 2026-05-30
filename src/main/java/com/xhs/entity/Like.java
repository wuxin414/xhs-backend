package com.xhs.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Like {
    private Long id;
    private Long userId;
    private Long noteId;
    private LocalDateTime createTime;
}