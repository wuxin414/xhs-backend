package com.xhs.controller;

import com.xhs.common.Result;
import com.xhs.dto.ChatSessionDTO;
import com.xhs.dto.MessageDTO;
import com.xhs.dto.SendMessageDTO;
import com.xhs.interceptor.LoginInterceptor;
import com.xhs.service.MessageService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/message")
@RequiredArgsConstructor
public class MessageController {

    private final MessageService messageService;

    /**
     * 发送一条私信
     */
    @PostMapping("/send")
    public Result<MessageDTO> send(@RequestBody SendMessageDTO dto) {
        Long userId = LoginInterceptor.LOGIN_USER.get();
        MessageDTO result = messageService.send(userId, dto);
        return Result.success(result);
    }

    /**
     * 获取当前用户的会话列表（消息首页）
     */
    @GetMapping("/sessions")
    public Result<List<ChatSessionDTO>> sessions() {
        Long userId = LoginInterceptor.LOGIN_USER.get();
        List<ChatSessionDTO> list = messageService.getSessions(userId);
        return Result.success(list);
    }

    /**
     * 获取与某用户的聊天记录
     */
    @GetMapping("/chat/{partnerId}")
    public Result<List<MessageDTO>> chat(
            @PathVariable Long partnerId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "50") int size
    ) {
        Long userId = LoginInterceptor.LOGIN_USER.get();
        List<MessageDTO> list = messageService.getMessages(userId, partnerId, page, size);
        return Result.success(list);
    }

    /**
     * 标记与某用户的会话为已读
     */
    @PostMapping("/read/{partnerId}")
    public Result<Void> read(@PathVariable Long partnerId) {
        Long userId = LoginInterceptor.LOGIN_USER.get();
        messageService.markAsRead(userId, partnerId);
        return Result.success();
    }
}
