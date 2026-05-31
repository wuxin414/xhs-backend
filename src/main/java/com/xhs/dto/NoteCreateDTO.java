package com.xhs.dto;

import lombok.Data;

@Data
public class NoteCreateDTO {
    private String title;
    private String content;
    private String images;  // 逗号分隔的图片URL
}
