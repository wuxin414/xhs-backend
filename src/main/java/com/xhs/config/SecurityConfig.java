package com.xhs.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                // 关闭 CSRF（前后端分离项目必须关）
                .csrf(csrf -> csrf.disable())

                // 因为使用自定义 JWT 认证
                // 关闭默认的表单登录
                .formLogin(form -> form.disable())
                // 关闭 HTTP Basic 认证
                .httpBasic(basic -> basic.disable())

                // 无状态会话，不创建 session（JWT 无状态）
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                // 所有请求放行到 Controller 层，由 LoginInterceptor 统一鉴权
                .authorizeHttpRequests(auth -> auth.anyRequest().permitAll());

        return http.build();
    }
}