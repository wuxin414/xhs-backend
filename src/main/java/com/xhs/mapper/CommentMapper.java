package com.xhs.mapper;

import com.xhs.entity.Comment;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

@Mapper
public interface CommentMapper {

    Comment selectById(Long id);

    // 新增评论
    int insert(Comment comment);

    // 修改评论状态（逻辑删除）
    int updateStatus(Long id, Integer status);

    // 根据笔记id查评论
    List<Comment> selectByNoteId(Long noteId);
}