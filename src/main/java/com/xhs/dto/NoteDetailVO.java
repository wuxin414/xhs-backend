package com.xhs.dto;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 笔记详情VO：包含发布人昵称、头像
 */
@Data
public class NoteDetailVO {
    private Long id;
    private Long userId;
    private String title;
    private String content;
    private String images;
    private Integer likeCount;
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    // 发布人信息
    private String nickname;
    private String avatar;
}
