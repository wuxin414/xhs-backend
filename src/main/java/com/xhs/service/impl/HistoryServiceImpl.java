package com.xhs.service.impl;

import com.xhs.common.PageResult;
import com.xhs.common.enums.ResultCode;
import com.xhs.common.exception.BusinessException;
import com.xhs.dto.NoteDetailVO;
import com.xhs.interceptor.LoginInterceptor;
import com.xhs.mapper.HistoryMapper;
import com.xhs.mapper.NoteMapper;
import com.xhs.service.HistoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class HistoryServiceImpl implements HistoryService {

    private final HistoryMapper historyMapper;
    private final NoteMapper noteMapper;

    /**
     * 记录浏览：首次浏览插入记录，重复浏览更新浏览时间
     */
    @Override
    @Transactional
    public void record(Long noteId) {
        Long userId = LoginInterceptor.LOGIN_USER.get();

        // 检查笔记是否存在
        if (noteMapper.selectById(noteId) == null) {
            throw new BusinessException(ResultCode.NOTE_NOT_EXIST);
        }

        // 检查是否已有浏览记录
        if (historyMapper.exists(userId, noteId) > 0) {
            // 已存在 → 更新浏览时间
            historyMapper.updateTime(userId, noteId);
        } else {
            // 不存在 → 插入新记录
            historyMapper.insert(userId, noteId);
        }
    }

    /**
     * 分页获取当前用户的浏览记录列表
     */
    @Override
    public PageResult<NoteDetailVO> getHistoryNotes(int page, int size) {
        Long userId = LoginInterceptor.LOGIN_USER.get();
        int offset = (page - 1) * size;
        List<NoteDetailVO> list = historyMapper.selectHistoryNotesByUserId(userId, offset, size);
        int total = historyMapper.countByUserId(userId);
        return PageResult.build((long) total, list);
    }
}
