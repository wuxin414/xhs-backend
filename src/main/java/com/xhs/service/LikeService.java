package com.xhs.service;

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
}
