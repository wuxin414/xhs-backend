package com.xhs.service;

import com.xhs.common.PageResult;
import com.xhs.dto.NoteCreateDTO;
import com.xhs.dto.NoteDetailVO;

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

    /**
     * 获取当前用户的笔记列表（支持按可见性筛选：-1=全部, 0=公开, 1=私密）
     */
    PageResult<NoteDetailVO> myNotes(int page, int size, Integer visibility);

    /**
     * 按合集ID获取当前用户的笔记列表
     */
    PageResult<NoteDetailVO> myNotesByCollection(int page, int size, Long collectionId);

    /**
     * 设置笔记可见性（公开/私密）
     */
    void setVisibility(Long noteId, Integer visibility);

    /**
     * 获取当前用户的笔记统计（公开数、私密数、合集数）
     */
    int[] getMyNoteStats();

    /**
     * 获取某用户的公开笔记列表（查看他人主页用）
     */
    PageResult<NoteDetailVO> userPublicNotes(Long userId, int page, int size);

    /**
     * 统计某用户的公开笔记数量
     */
    int countUserPublicNotes(Long userId);

    /**
     * 获取关注用户的公开笔记分页列表
     */
    PageResult<NoteDetailVO> followingNotes(int page, int size);
}
