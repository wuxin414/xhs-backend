package com.xhs.mapper;

import com.xhs.dto.NoteDetailVO;
import com.xhs.entity.Favorite;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface FavoriteMapper {

    // 添加收藏
    int insert(Favorite favorite);

    // 取消收藏
    int delete(@Param("userId") Long userId, @Param("noteId") Long noteId);

    // 检查是否已收藏
    int exists(@Param("userId") Long userId, @Param("noteId") Long noteId);

    // 获取用户收藏的笔记列表（分页用）
    List<NoteDetailVO> selectFavoriteNotesByUserId(@Param("userId") Long userId);

    // 统计用户收藏数
    int countByUserId(@Param("userId") Long userId);
}
