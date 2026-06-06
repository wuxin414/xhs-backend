package com.xhs.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class UserSetting {
    private Long id;
    private Long userId;
    private Integer fontSize;       // -1=小, 0=默认(中), 1=大
    private Integer darkMode;       // 0=关闭, 1=开启
    private Integer useSystemFont;  // 0=关闭(使用系统默认字体), 1=开启
    private Integer autoRefresh;    // 0=关闭, 1=开启
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
