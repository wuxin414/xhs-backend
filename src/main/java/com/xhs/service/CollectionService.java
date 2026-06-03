package com.xhs.service;

import com.xhs.entity.NoteAlbum;
import java.util.List;

public interface CollectionService {

    /** 创建合集 */
    NoteAlbum create(String name, String description);

    /** 编辑合集 */
    void update(Long id, String name, String description);

    /** 删除合集 */
    void delete(Long id);

    /** 获取当前用户的合集列表 */
    List<NoteAlbum> myCollections();

    /** 将笔记添加到合集 */
    void addNote(Long noteId, Long collectionId);

    /** 将笔记从合集中移除 */
    void removeNote(Long noteId, Long collectionId);

    /** 获取笔记所属的合集ID列表 */
    List<Long> getCollectionIdsByNoteId(Long noteId);
}
