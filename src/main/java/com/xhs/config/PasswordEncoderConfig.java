package com.xhs.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * 配置了 Spring Security 的 BCryptPasswordEncoder，用于用户密码的安全加密存储。
 * 目前用在了
 * UserServiceImpl.register() 注册时加密密码、
 * UserServiceImpl.login() 登录时校验密码、
 * AccountSecurityServiceImpl 修改密码时
 */
@Configuration
public class PasswordEncoderConfig {  // 类名改成 Config，和接口区分开
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();  // 提供 BCrypt 密码加密器 Bean
    }
}