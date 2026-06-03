package com.xhs.mapper;

import com.xhs.entity.Like;
import com.xhs.entity.Note;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface LikeMapper {

    // 新增点赞
    int insert(Like like);

    // 取消点赞
    int deleteByUserIdAndNoteId(Long userId, Long noteId);

    // 查询是否已点赞
    Like selectByUserAndNote(Long userId, Long noteId);

    // 分页查询用户赞过的笔记列表
    List<Note> selectLikedNotesByUserId(@Param("userId") Long userId,
                                        @Param("offset") int offset,
                                        @Param("size") int size);

    // 统计用户赞过的笔记数
    int countByUserId(@Param("userId") Long userId);
}