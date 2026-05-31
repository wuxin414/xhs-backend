package com.xhs.dto;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 评论展示VO：含发布人信息 + 子回复列表
 */
@Data
public class CommentVO {
    private Long id;
    private Long noteId;
    private Long userId;
    private String content;
    private Long parentId;
    private Integer status;
    private LocalDateTime createTime;

    // 发布人信息
    private String nickname;
    private String avatar;

    // 子回复列表
    private List<CommentVO> replies;
}
