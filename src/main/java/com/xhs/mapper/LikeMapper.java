package com.xhs.mapper;

import com.xhs.entity.Like;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface LikeMapper {

    // 新增点赞
    int insert(Like like);

    // 取消点赞
    int deleteByUserIdAndNoteId(Long userId, Long noteId);

    // 查询是否已点赞
    Like selectByUserAndNote(Long userId, Long noteId);
}