package com.xhs.dto;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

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
    private Integer visibility;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    // 发布人信息
    private String nickname;
    private String avatar;

    // 合集名称列表（逗号分隔，用于列表展示）
    private String collectionNames;
}
