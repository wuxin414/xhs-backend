package com.xhs.dto;

import lombok.Data;

/**
 * 评论发布请求DTO
 */
@Data
public class CommentCreateDTO {
    private Long noteId;
    private String content;
    private Long parentId;  // 父评论ID，一级评论传0
}
