package com.xhs.service.impl;

import com.xhs.dto.ChatSessionDTO;
import com.xhs.dto.MessageDTO;
import com.xhs.dto.SendMessageDTO;
import com.xhs.entity.Message;
import com.xhs.mapper.MessageMapper;
import com.xhs.service.MessageService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MessageServiceImpl implements MessageService {

    private final MessageMapper messageMapper;

    @Override
    public MessageDTO send(Long userId, SendMessageDTO dto) {
        if (dto.getContent() == null || dto.getContent().trim().isEmpty()) {
            throw new IllegalArgumentException("消息内容不能为空");
        }
        if (userId.equals(dto.getReceiverId())) {
            throw new IllegalArgumentException("不能给自己发消息");
        }

        Message msg = new Message();
        msg.setSenderId(userId);
        msg.setReceiverId(dto.getReceiverId());
        msg.setContent(dto.getContent().trim());
        msg.setIsRead(0);
        msg.setStatus(0);
        msg.setCreateTime(LocalDateTime.now());
        messageMapper.insert(msg);

        MessageDTO result = new MessageDTO();
        result.setId(msg.getId());
        result.setSenderId(msg.getSenderId());
        result.setReceiverId(msg.getReceiverId());
        result.setContent(msg.getContent());
        result.setIsRead(msg.getIsRead());
        result.setStatus(msg.getStatus());
        result.setCreateTimeRaw(msg.getCreateTime());
        return result;
    }

    @Override
    public List<ChatSessionDTO> getSessions(Long userId) {
        return messageMapper.selectSessions(userId);
    }

    @Override
    public List<MessageDTO> getMessages(Long userId, Long partnerId, int page, int size) {
        int offset = (page - 1) * size;
        return messageMapper.selectMessages(userId, partnerId, offset, size);
    }

    @Override
    public void markAsRead(Long userId, Long partnerId) {
        messageMapper.markAsRead(partnerId, userId);
    }
}
