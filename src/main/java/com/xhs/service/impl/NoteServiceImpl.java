package com.xhs.service.impl;

import com.xhs.common.PageResult;
import com.xhs.common.enums.NoteStatus;
import com.xhs.common.enums.ResultCode;
import com.xhs.common.exception.BusinessException;
import com.xhs.dto.NoteCreateDTO;
import com.xhs.dto.NoteDetailVO;
import com.xhs.entity.Note;
import com.xhs.interceptor.LoginInterceptor;
import com.xhs.mapper.CollectionMapper;
import com.xhs.mapper.FollowMapper;
import com.xhs.mapper.NoteMapper;
import com.xhs.mapper.NoteCollectionMapper;
import com.xhs.service.NoteService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

@Service
@RequiredArgsConstructor
public class NoteServiceImpl implements NoteService {

    private final NoteMapper noteMapper;
    private final NoteCollectionMapper noteCollectionMapper;
    private final CollectionMapper collectionMapper;
    private final FollowMapper followMapper;

    /**
     * 发布笔记
     */
    @Override
    public void publish(NoteCreateDTO dto) {
        Long userId = LoginInterceptor.LOGIN_USER.get();

        // 标题不能为空
        if (!StringUtils.hasText(dto.getTitle())) {
            throw new BusinessException(ResultCode.NOTE_TITLE_EMPTY);
        }

        Note note = new Note();
        note.setUserId(userId);
        note.setTitle(dto.getTitle());
        note.setContent(dto.getContent());
        note.setImages(dto.getImages());
        note.setLikeCount(0);
        note.setStatus(NoteStatus.NORMAL.getCode());
        note.setVisibility(0);  // 默认公开
        note.setCreateTime(LocalDateTime.now());
        note.setUpdateTime(LocalDateTime.now());

        noteMapper.insert(note);
    }

    /**
     * 笔记分页列表（瀑布流）
     */
    @Override
    public PageResult<NoteDetailVO> pageList(int page, int size) {
        PageHelper.startPage(page, size);
        List<NoteDetailVO> list = noteMapper.selectList();
        PageInfo<NoteDetailVO> pageInfo = new PageInfo<>(list);
        return PageResult.build(pageInfo.getTotal(), pageInfo.getList());
    }

    /**
     * 笔记详情：关联发布人昵称头像
     */
    @Override
    public NoteDetailVO detail(Long id) {
        NoteDetailVO vo = noteMapper.selectDetailById(id);
        if (vo == null) {
            throw new BusinessException(ResultCode.NOTE_NOT_EXIST);
        }
        return vo;
    }

    /**
     * 搜索笔记：根据关键词模糊匹配标题和内容，分页返回
     */
    @Override
    public PageResult<NoteDetailVO> search(String keyword, int page, int size) {
        if (!StringUtils.hasText(keyword)) {
            return PageResult.build(0L, List.of());
        }
        PageHelper.startPage(page, size);
        List<NoteDetailVO> list = noteMapper.searchByKeyword(keyword.trim());
        PageInfo<NoteDetailVO> pageInfo = new PageInfo<>(list);
        return PageResult.build(pageInfo.getTotal(), pageInfo.getList());
    }

    /**
     * 获取当前用户的笔记列表（支持按可见性筛选：-1=全部, 0=公开, 1=私密）
     */
    @Override
    public PageResult<NoteDetailVO> myNotes(int page, int size, Integer visibility) {
        Long userId = LoginInterceptor.LOGIN_USER.get();
        PageHelper.startPage(page, size);
        List<NoteDetailVO> list;
        if (visibility == null || visibility == -1) {
            list = noteMapper.selectByUserId(userId);
        } else {
            list = noteMapper.selectByUserIdAndVisibility(userId, visibility);
        }
        // 填充合集名称
        for (NoteDetailVO vo : list) {
            vo.setCollectionNames(noteCollectionMapper.selectCollectionNamesByNoteId(vo.getId()));
        }
        PageInfo<NoteDetailVO> pageInfo = new PageInfo<>(list);
        return PageResult.build(pageInfo.getTotal(), pageInfo.getList());
    }

    /**
     * 按合集ID获取当前用户的笔记列表
     */
    @Override
    public PageResult<NoteDetailVO> myNotesByCollection(int page, int size, Long collectionId) {
        PageHelper.startPage(page, size);
        List<NoteDetailVO> list = noteMapper.selectByCollectionId(collectionId);
        for (NoteDetailVO vo : list) {
            vo.setCollectionNames(noteCollectionMapper.selectCollectionNamesByNoteId(vo.getId()));
        }
        PageInfo<NoteDetailVO> pageInfo = new PageInfo<>(list);
        return PageResult.build(pageInfo.getTotal(), pageInfo.getList());
    }

    /**
     * 设置笔记可见性（公开/私密）
     */
    @Override
    public void setVisibility(Long noteId, Integer visibility) {
        Long userId = LoginInterceptor.LOGIN_USER.get();
        Note note = noteMapper.selectById(noteId);
        if (note == null) {
            throw new BusinessException(ResultCode.NOTE_NOT_EXIST);
        }
        if (!note.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.FORBIDDEN);
        }
        if (visibility != 0 && visibility != 1) {
            throw new BusinessException(ResultCode.PARAM_ERROR);
        }
        noteMapper.updateVisibility(noteId, visibility);
    }

    /**
     * 获取当前用户的笔记统计（公开数、私密数、合集数）
     */
    @Override
    public int[] getMyNoteStats() {
        Long userId = LoginInterceptor.LOGIN_USER.get();
        int publicCount = noteMapper.countByUserIdAndVisibility(userId, 0);
        int privateCount = noteMapper.countByUserIdAndVisibility(userId, 1);
        int collectionCount = collectionMapper.selectByUserId(userId).size();
        return new int[]{publicCount, privateCount, collectionCount};
    }

    @Override
    public PageResult<NoteDetailVO> userPublicNotes(Long userId, int page, int size) {
        PageHelper.startPage(page, size);
        List<NoteDetailVO> list = noteMapper.selectByUserIdAndVisibility(userId, 0);
        PageInfo<NoteDetailVO> pageInfo = new PageInfo<>(list);
        return PageResult.build(pageInfo.getTotal(), pageInfo.getList());
    }

    @Override
    public int countUserPublicNotes(Long userId) {
        return noteMapper.countByUserIdAndVisibility(userId, 0);
    }

    // ===== 关注笔记 =====

    @Override
    public PageResult<NoteDetailVO> followingNotes(int page, int size) {
        Long userId = LoginInterceptor.LOGIN_USER.get();
        // 获取关注的用户ID列表
        List<Long> followingIds = followMapper.selectFollowingIds(userId);
        if (followingIds == null || followingIds.isEmpty()) {
            return PageResult.build(0L, Collections.emptyList());
        }
        PageHelper.startPage(page, size);
        List<NoteDetailVO> list = noteMapper.selectByUserIds(followingIds);
        PageInfo<NoteDetailVO> pageInfo = new PageInfo<>(list);
        return PageResult.build(pageInfo.getTotal(), pageInfo.getList());
    }
}