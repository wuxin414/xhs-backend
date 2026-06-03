package com.xhs.service;

import com.xhs.common.PageResult;
import com.xhs.dto.NoteCreateDTO;
import com.xhs.dto.NoteDetailVO;
import com.xhs.entity.Note;

public interface NoteService {

    /**
     * 发布笔记：关联用户ID、保存标题/内容/图片URL、默认状态正常
     */
    void publish(NoteCreateDTO dto);

    /**
     * 笔记分页列表（瀑布流，含发布者昵称头像）
     */
    PageResult<NoteDetailVO> pageList(int page, int size);

    /**
     * 笔记详情：根据ID查询笔记详情、关联发布人昵称头像
     */
    NoteDetailVO detail(Long id);

    /**
     * 搜索笔记：根据关键词模糊匹配标题和内容，分页返回
     */
    PageResult<NoteDetailVO> search(String keyword, int page, int size);
}
