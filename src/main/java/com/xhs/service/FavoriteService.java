package com.xhs.service;

import com.xhs.common.PageResult;
import com.xhs.dto.NoteDetailVO;

public interface FavoriteService {

    /**
     * 收藏/取消收藏笔记（toggle）
     * @return true=已收藏, false=已取消
     */
    boolean toggle(Long noteId);

    /**
     * 检查当前用户是否收藏了该笔记
     */
    boolean isFavorited(Long noteId);

    /**
     * 获取当前用户的收藏笔记列表（分页）
     */
    PageResult<NoteDetailVO> myFavorites(int page, int size);

    /**
     * 获取当前用户的收藏数
     */
    int getMyFavoriteCount();
}
