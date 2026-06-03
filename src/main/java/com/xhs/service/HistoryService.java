package com.xhs.service;

import com.xhs.common.PageResult;
import com.xhs.dto.NoteDetailVO;

public interface HistoryService {

    /**
     * 记录浏览：首次浏览插入记录，重复浏览更新浏览时间
     */
    void record(Long noteId);

    /**
     * 分页获取当前用户的浏览记录列表（按最近浏览时间倒序）
     */
    PageResult<NoteDetailVO> getHistoryNotes(int page, int size);
}
