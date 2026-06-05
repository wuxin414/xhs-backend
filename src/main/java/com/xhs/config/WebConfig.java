package com.xhs.config;

import com.xhs.interceptor.LoginInterceptor;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Path;
import java.nio.file.Paths;

@Configuration
@RequiredArgsConstructor
public class WebConfig implements WebMvcConfigurer {

    // 注入登录拦截器
    private final LoginInterceptor loginInterceptor;

    // 与 FileServiceImpl 使用同一个配置项，确保路径一致
    @Value("${app.upload.path:${user.dir}/upload/images}")
    private String uploadPath;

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
                        "/comment/list/**"     // 放行评论列表（游客可查看）
                        // 注意：收藏状态查询需要登录（需要userId），不放行
                );
    }

    // 静态资源映射：访问 /images/** → 自动去配置的图片目录找文件
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 规范化路径，确保以 file: 开头，以 / 结尾
        Path absPath = Paths.get(uploadPath).toAbsolutePath().normalize();
        String location = "file:" + absPath.toString().replace("\\", "/") + "/";
        registry.addResourceHandler("/images/**")
                .addResourceLocations(location);
    }
}