package com.xhs.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

//允许所有来源、请求方法跨域访问，解决前后端联调的跨域问题。
@Configuration
public class CorsConfig {

    @Bean
    public CorsFilter corsFilter() {
        // 1. 创建跨域配置对象
        CorsConfiguration config = new CorsConfiguration();
        config.addAllowedOriginPattern("*");  // 允许所有来源（前端地址随便是什么都能访问）
        config.addAllowedMethod("*");  // 允许所有请求方式：GET、POST、PUT、DELETE...
        config.addAllowedHeader("*");  // 允许所有请求头（token、token参数都能带）
        config.setAllowCredentials(true);  // 允许发送 Cookie（登录信息、Session 能正常传递）
        config.setMaxAge(3600L);  // 预检请求有效期 3600 秒，1小时内不用再发 OPTIONS 预检

        // 2. 创建配置源：给哪些路径启用跨域
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);  // /** 表示：所有接口都启用跨域

        // 3. 返回一个跨域过滤器
        return new CorsFilter(source);
    }
}