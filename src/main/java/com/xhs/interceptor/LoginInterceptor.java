package com.xhs.interceptor;

import com.xhs.common.enums.ResultCode;
import com.xhs.common.Result;
import com.xhs.common.util.JwtUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 登录拦截器：校验Token是否有效
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class LoginInterceptor implements HandlerInterceptor {

    private final JwtUtil jwtUtil;
    private final ObjectMapper objectMapper = new ObjectMapper();

    // 线程本地变量：存储当前登录用户ID
    public static ThreadLocal<Long> LOGIN_USER = new ThreadLocal<>();

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 1. 获取请求头中的token
        String token = request.getHeader("token");

        // 2. 没有token → 未登录
        if (token == null || token.trim().isEmpty()) {
            log.warn("请求路径：{}，未携带token", request.getRequestURI());
            returnError(response, ResultCode.UNAUTHORIZED);
            return false;
        }

        // 3. 校验token是否有效
        boolean valid = jwtUtil.validateToken(token);
        if (!valid) {
            log.warn("token无效或已过期：{}", token);
            returnError(response, ResultCode.UNAUTHORIZED);
            return false;
        }

        // 4. 解析用户ID，存入ThreadLocal
        Long userId = jwtUtil.getUserId(token);
        LOGIN_USER.set(userId);
        log.info("当前登录用户ID：{}，请求路径：{}", userId, request.getRequestURI());

        return true;
    }

    /**
     * 统一返回错误信息
     */
    private void returnError(HttpServletResponse response, ResultCode resultCode) throws Exception {
        response.setContentType("application/json;charset=utf-8");
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        Result<Void> result = Result.error(resultCode);
        response.getWriter().write(objectMapper.writeValueAsString(result));
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
        // 清除ThreadLocal，防止内存泄漏
        LOGIN_USER.remove();
    }
}

/*
  核心机制: `ThreadLocal<Long>` 存储当前请求的用户ID
  工作流程: 请求到达 → `preHandle()` 解析 Token → 存入 ThreadLocal → Controller/Service 通过 `getCurrentUserId()` 获取 → `afterCompletion()` 清除
  为什么用 ThreadLocal: 每个HTTP请求对应一个线程，ThreadLocal 天然隔离，无需传递参数。请求结束自动清除，安全，不混乱。
  注册位置: `WebConfig.addInterceptors()` 中注册，排除 `/user/login` 和 `/user/register`
 */