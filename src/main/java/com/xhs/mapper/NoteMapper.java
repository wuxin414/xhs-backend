package com.xhs.mapper;

import com.xhs.entity.Note;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

@Mapper
public interface NoteMapper {

    Note selectById(Long id);

    // 新增笔记
    int insert(Note note);

    // 修改笔记
    int update(Note note);

    // 更新点赞数
    int updateLikeCount(Long id, int count);

    // 逻辑删除/状态修改
    int updateStatus(Long id, Integer status);

    List<Note> selectList();
}