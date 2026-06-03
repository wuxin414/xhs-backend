package com.xhs.mapper;

import com.xhs.entity.NoteAlbum;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

@Mapper
public interface CollectionMapper {

    int insert(NoteAlbum noteAlbum);

    int update(NoteAlbum noteAlbum);

    int updateStatus(Long id, Integer status);

    NoteAlbum selectById(Long id);

    List<NoteAlbum> selectByUserId(Long userId);

    int updateNoteCount(Long id, int delta);
}
