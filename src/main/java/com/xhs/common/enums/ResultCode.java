package com.xhs.common.enums;

import lombok.Getter;

@Getter
public enum ResultCode {

    SUCCESS(200, "操作成功"),
    PARAM_ERROR(400, "参数错误"),
    UNAUTHORIZED(401, "未登录"),
    FORBIDDEN(403, "无权限"),
    SERVER_ERROR(500, "服务器异常"),
    FILE_UPLOAD_ERROR(501, "文件上传失败"),

    // 用户异常
    USERNAME_EXIST(1001, "用户名已存在"),
    USER_NOT_EXIST(1002, "用户不存在"),
    PASSWORD_ERROR(1003, "密码错误"),
    PASSWORD_NOT_SET(1004, "密码未设置"),
    PASSWORD_ALREADY_SET(1005, "密码已设置"),
    OLD_PASSWORD_ERROR(1006, "旧密码错误"),
    NEW_PASSWORD_SAME(1007, "新密码不能与旧密码相同"),
    PASSWORD_LENGTH_ERROR(1008, "密码长度需为6-20位"),

    // 笔记异常
    NOTE_NOT_EXIST(2001, "笔记不存在"),
    NOTE_TITLE_EMPTY(2002, "笔记标题不能为空"),

    // 评论异常
    COMMENT_NOT_EXIST(3001, "评论不存在"),

    // 点赞异常
    LIKE_REPEAT(4001, "请勿重复点赞"),

    // 收藏异常
    FAVORITE_ALREADY(5001, "已收藏该笔记"),
    FAVORITE_NOT_EXIST(5002, "未收藏该笔记");


    // 这两个字段，用来存 码 和 消息
    private final Integer code;
    private final String message;
    // 构造方法：给枚举赋值
    ResultCode(Integer code, String message) {
        this.code = code;
        this.message = message;
    }
}