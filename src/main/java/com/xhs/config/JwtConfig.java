package com.xhs.config;

import jakarta.annotation.PostConstruct;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;


//读取配置文件中的 JWT 密钥和过期时间，为后续 Token 生成与解析做准备。
@Data
@Component
@ConfigurationProperties(prefix = "jwt")
public class JwtConfig {
    //到 application.yml 中修改对应的值
    private String secret;
    private Long expirationMs;
}