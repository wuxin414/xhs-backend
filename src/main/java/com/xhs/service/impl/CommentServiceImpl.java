package com.xhs.service.impl;

import com.xhs.common.enums.CommentStatus;
import com.xhs.common.enums.ResultCode;
import com.xhs.common.exception.BusinessException;
import com.xhs.dto.CommentCreateDTO;
import com.xhs.dto.CommentVO;
import com.xhs.entity.Comment;
import com.xhs.entity.Note;
import com.xhs.interceptor.LoginInterceptor;
import com.xhs.mapper.CommentMapper;
import com.xhs.mapper.NoteMapper;
import com.xhs.service.CommentService;
import com.xhs.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CommentServiceImpl implements CommentService {

    private final CommentMapper commentMapper;
    private final NoteMapper noteMapper;
    private final NotificationService notificationService;

    /**
     * 发布评论：支持一级评论(parentId=0) 和 子回复(parentId=父评论ID)
     */
    @Override
    public void publish(CommentCreateDTO dto) {
        Long userId = LoginInterceptor.LOGIN_USER.get();

        // 内容不能为空
        if (!StringUtils.hasText(dto.getContent())) {
            throw new BusinessException(ResultCode.PARAM_ERROR);
        }

        Comment comment = new Comment();
        comment.setNoteId(dto.getNoteId());
        comment.setUserId(userId);
        comment.setContent(dto.getContent());
        comment.setParentId(dto.getParentId() != null ? dto.getParentId() : 0L);
        comment.setStatus(CommentStatus.NORMAL.getCode());
        comment.setCreateTime(LocalDateTime.now());
        comment.setUpdateTime(LocalDateTime.now());

        commentMapper.insert(comment);

        // 通知笔记作者：有人评论了你的笔记
        Note note = noteMapper.selectById(dto.getNoteId());
        if (note != null && !note.getUserId().equals(userId)) {
            String notifyContent = "评论了你的笔记";
            if (dto.getParentId() != null && dto.getParentId() > 0) {
                // 是回复子评论，通知被回复者
                Comment parentComment = commentMapper.selectById(dto.getParentId());
                if (parentComment != null && !parentComment.getUserId().equals(userId)) {
                    notificationService.createNotification(3, userId, parentComment.getUserId(),
                            dto.getNoteId(), "回复了你的评论");
                }
                // 同时也通知笔记作者（如果不是同一人）
                if (!note.getUserId().equals(parentComment.getUserId())) {
                    notificationService.createNotification(3, userId, note.getUserId(),
                            dto.getNoteId(), "评论了你的笔记");
                }
            } else {
                notificationService.createNotification(3, userId, note.getUserId(),
                        dto.getNoteId(), notifyContent);
            }
        }
    }

    /**
     * 逻辑删除评论：status改为1
     */
    @Override
    public void delete(Long id) {
        Comment comment = commentMapper.selectById(id);
        if (comment == null) {
            throw new BusinessException(ResultCode.COMMENT_NOT_EXIST);
        }
        commentMapper.updateStatus(id, CommentStatus.DELETED.getCode());
    }

    /**
     * 笔记评论分页查询：一级评论 + 子回复树形结构
     */
    @Override
    public List<CommentVO> listByNoteId(Long noteId) {
        // 1. 查询所有一级评论
        List<CommentVO> firstLevelComments = commentMapper.selectFirstLevelByNoteId(noteId);

        // 2. 为每条一级评论查询子回复
        for (CommentVO comment : firstLevelComments) {
            List<CommentVO> replies = commentMapper.selectRepliesByParentId(comment.getId());
            comment.setReplies(replies);
        }

        return firstLevelComments;
    }
}