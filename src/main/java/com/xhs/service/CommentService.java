package com.xhs.service;

import com.xhs.dto.CommentCreateDTO;
import com.xhs.dto.CommentVO;

import java.util.List;

public interface CommentService {

    /**
     * 发布评论（一级评论 parentId=0 或 子回复 parentId=父评论ID）
     */
    void publish(CommentCreateDTO dto);

    /**
     * 逻辑删除评论：修改 status=1
     */
    void delete(Long id);

    /**
     * 笔记评论分页查询：一级评论 + 子回复树形结构
     */
    List<CommentVO> listByNoteId(Long noteId);
}
