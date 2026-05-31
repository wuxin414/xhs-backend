package com.xhs.service.impl;

import com.xhs.common.enums.CommentStatus;
import com.xhs.dto.CommentCreateDTO;
import com.xhs.dto.CommentVO;
import com.xhs.entity.Comment;
import com.xhs.interceptor.LoginInterceptor;
import com.xhs.mapper.CommentMapper;
import com.xhs.service.CommentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CommentServiceImpl implements CommentService {

    private final CommentMapper commentMapper;

    /**
     * 发布评论：支持一级评论(parentId=0) 和 子回复(parentId=父评论ID)
     */
    @Override
    public void publish(CommentCreateDTO dto) {
        Long userId = LoginInterceptor.LOGIN_USER.get();

        Comment comment = new Comment();
        comment.setNoteId(dto.getNoteId());
        comment.setUserId(userId);
        comment.setContent(dto.getContent());
        comment.setParentId(dto.getParentId() != null ? dto.getParentId() : 0L);
        comment.setStatus(CommentStatus.NORMAL.getCode());
        comment.setCreateTime(LocalDateTime.now());
        comment.setUpdateTime(LocalDateTime.now());

        commentMapper.insert(comment);
    }

    /**
     * 逻辑删除评论：status改为1
     */
    @Override
    public void delete(Long id) {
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