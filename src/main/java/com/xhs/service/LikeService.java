package com.xhs.service;

import com.xhs.common.PageResult;
import com.xhs.entity.Note;

public interface LikeService {

    /**
     * 点赞/取消点赞：@Transactional 事务保证
     * 未点赞 → 插入记录 + 点赞数+1
     * 已点赞 → 删除记录 + 点赞数-1
     * @return true=已点赞, false=未点赞
     */
    boolean toggle(Long noteId);

    /**
     * 查询当前用户是否已点赞某笔记
     */
    boolean isLiked(Long noteId);

    /**
     * 分页获取当前用户赞过的笔记列表
     */
    PageResult<Note> getLikedNotes(int page, int size);
}
