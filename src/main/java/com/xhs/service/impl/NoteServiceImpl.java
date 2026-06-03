package com.xhs.service.impl;

import com.xhs.common.PageResult;
import com.xhs.common.enums.NoteStatus;
import com.xhs.common.enums.ResultCode;
import com.xhs.common.exception.BusinessException;
import com.xhs.dto.NoteCreateDTO;
import com.xhs.dto.NoteDetailVO;
import com.xhs.entity.Note;
import com.xhs.interceptor.LoginInterceptor;
import com.xhs.mapper.NoteMapper;
import com.xhs.service.NoteService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class NoteServiceImpl implements NoteService {

    private final NoteMapper noteMapper;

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
}