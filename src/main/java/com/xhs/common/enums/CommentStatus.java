package com.xhs.common.enums;

import lombok.Getter;

@Getter
public enum CommentStatus {

    NORMAL(0, "正常"),
    DELETED(1, "已删除");

    private final Integer code;
    private final String desc;

    CommentStatus(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }
}