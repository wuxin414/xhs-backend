package com.xhs;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class XhsBackendApplication {
    public static void main(String[] args) {
        SpringApplication.run(XhsBackendApplication.class, args);  // 启动 Spring 容器、内置 Tomcat、加载所有 Bean
    }
}
