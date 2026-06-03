package com.xhs.dto;

import lombok.Data;

/**
 * 关注/粉丝列表中的用户信息
 */
@Data
public class FollowUserDTO {
    private Long id;
    private String nickname;
    private String avatar;
    private String bio;
    private boolean followed;       // 当前登录用户是否已关注此人
}
