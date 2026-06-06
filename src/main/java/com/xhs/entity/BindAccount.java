package com.xhs.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class BindAccount {
    private Long id;
    private Long userId;
    private Integer bindType;   // 1=微信, 2=微博, 3=QQ
    private String openId;
    private String nickname;
    private String avatar;
    private LocalDateTime createTime;
}
