package com.xhs.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;


//配置了 Spring Security 的 BCryptPasswordEncoder，用于用户密码的安全加密存储。
@Configuration
public class PasswordEncoderConfig {  // 类名改成 Config，和接口区分开

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}