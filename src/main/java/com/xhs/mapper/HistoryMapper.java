package com.xhs.mapper;

import com.xhs.dto.NoteDetailVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface HistoryMapper {

    /** 插入浏览记录（首次浏览） */
    int insert(@Param("userId") Long userId, @Param("noteId") Long noteId);

    /** 更新浏览时间（重复浏览时更新 update_time） */
    int updateTime(@Param("userId") Long userId, @Param("noteId") Long noteId);

    /** 检查是否已有浏览记录 */
    int exists(@Param("userId") Long userId, @Param("noteId") Long noteId);

    /** 分页查询用户浏览过的笔记列表（按最近浏览时间倒序） */
    List<NoteDetailVO> selectHistoryNotesByUserId(@Param("userId") Long userId,
                                                  @Param("offset") int offset,
                                                  @Param("size") int size);

    /** 统计用户浏览记录数 */
    int countByUserId(@Param("userId") Long userId);
}
