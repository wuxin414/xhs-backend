package com.xhs.mapper;

import com.xhs.entity.NoteCollection;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface NoteCollectionMapper {

    int insert(NoteCollection noteCollection);

    int delete(@Param("noteId") Long noteId, @Param("collectionId") Long collectionId);

    int deleteByNoteId(Long noteId);

    int deleteByCollectionId(Long collectionId);

    /** 查询笔记所属的合集ID列表 */
    List<Long> selectCollectionIdsByNoteId(Long noteId);

    /** 查询笔记所属的合集名称（逗号分隔） */
    String selectCollectionNamesByNoteId(Long noteId);

    /** 查询笔记是否已加入某合集 */
    int exists(@Param("noteId") Long noteId, @Param("collectionId") Long collectionId);
}
