package com.xhs.dto;

import lombok.Data;

@Data
public class UserStatsDTO {
    private Integer followingCount;
    private Integer followerCount;
    private Integer likedCount;
}
