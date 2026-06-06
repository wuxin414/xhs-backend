package com.xhs.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class LoginDevice {
    private Long id;
    private Long userId;
    private String deviceName;
    private String deviceInfo;
    private String loginIp;
    private LocalDateTime lastActive;
    private Integer isCurrent;  // 0=否, 1=是
}
