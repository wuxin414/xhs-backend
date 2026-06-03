package com.xhs.controller;

import com.xhs.common.Result;
import com.xhs.dto.NotificationDTO;
import com.xhs.dto.NotificationUnreadDTO;
import com.xhs.interceptor.LoginInterceptor;
import com.xhs.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/notification")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    /**
     * 获取各分类未读通知数量
     */
    @GetMapping("/unread-counts")
    public Result<NotificationUnreadDTO> unreadCounts() {
        Long userId = LoginInterceptor.LOGIN_USER.get();
        NotificationUnreadDTO dto = notificationService.getUnreadCounts(userId);
        return Result.success(dto);
    }

    /**
     * 获取通知列表（可按类型筛选，type=0或不传表示全部）
     */
    @GetMapping("/list")
    public Result<List<NotificationDTO>> list(@RequestParam(defaultValue = "0") Integer type) {
        Long userId = LoginInterceptor.LOGIN_USER.get();
        List<NotificationDTO> list = notificationService.getNotifications(userId, type);
        return Result.success(list);
    }

    /**
     * 将指定类型的通知标记为已读
     */
    @PostMapping("/read/{type}")
    public Result<Void> read(@PathVariable Integer type) {
        Long userId = LoginInterceptor.LOGIN_USER.get();
        notificationService.markReadByType(userId, type);
        return Result.success();
    }
}
