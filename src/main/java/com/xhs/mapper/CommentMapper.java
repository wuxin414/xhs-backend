package com.xhs.mapper;

import com.xhs.dto.CommentVO;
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

    // 查询一级评论（parentId=0，关联用户信息，仅正常状态）
    List<CommentVO> selectFirstLevelByNoteId(Long noteId);

    // 查询子回复（parentId=父评论ID，关联用户信息，仅正常状态）
    List<CommentVO> selectRepliesByParentId(Long parentId);
}