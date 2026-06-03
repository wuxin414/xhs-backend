package com.xhs.entity;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 笔记-合集关联表
 */
@Data
public class NoteCollection {
    private Long id;
    private Long noteId;
    private Long collectionId;
    private LocalDateTime createTime;
}
