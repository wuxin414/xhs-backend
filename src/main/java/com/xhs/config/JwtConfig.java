package com.xhs.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;


//读取配置文件中的 JWT 密钥和过期时间，为后续 Token 生成与解析做准备。
@Data
@Component
@ConfigurationProperties(prefix = "jwt")
public class JwtConfig {
    private String secret = "xhs_backend_secret_key_2026"; // 密钥，可自定义
    private Long expiration = 86400000L; // 过期时间，默认1天
}