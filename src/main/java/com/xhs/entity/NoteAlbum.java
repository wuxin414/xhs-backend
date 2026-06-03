package com.xhs.entity;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 笔记合集
 */
@Data
public class NoteAlbum {
    private Long id;
    private Long userId;
    private String name;
    private String description;
    private Integer status;      // 0=正常, 1=已删除
    private Integer noteCount;   // 笔记数量
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
