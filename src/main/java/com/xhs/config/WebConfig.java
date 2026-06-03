package com.xhs.config;

import com.xhs.interceptor.LoginInterceptor;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
@RequiredArgsConstructor
public class WebConfig implements WebMvcConfigurer {

    // 注入登录拦截器
    private final LoginInterceptor loginInterceptor;

    /**
     * 注册拦截器
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(loginInterceptor)
                .addPathPatterns("/**")         // 拦截所有请求
                .excludePathPatterns(           // 放行不需要登录的接口
                        "/user/login",          // 登录接口
                        "/user/register",       // 注册接口
                        "/error",               // 系统错误接口
                        "/images/**",           // 放行图片
                        "/file/**",             // 放行上传接口
                        "/note/list",           // 放行笔记列表（游客可浏览）
                        "/note/detail/**",      // 放行笔记详情（游客可查看）
                        "/note/search",         // 放行笔记搜索（游客可搜索）
                        "/comment/list/**",     // 放行评论列表（游客可查看）
                        "/favorite/status/**"   // 放行收藏状态查询（游客可查看）
                );
    }

    // 静态资源映射：访问 /images/** → 自动去本地 upload/images 找文件
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/images/**")
                .addResourceLocations("file:" + System.getProperty("user.dir") + "/upload/images/");
    }
}