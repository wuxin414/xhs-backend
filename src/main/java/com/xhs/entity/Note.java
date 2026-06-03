package com.xhs.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Note {
    private Long id;
    private Long userId;
    private String title;
    private String content;
    private String images;
    private Integer likeCount;
    private Integer status;       // 0=正常, 1=已删除
    private Integer visibility;   // 0=公开, 1=私密
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}