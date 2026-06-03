package com.xhs.service.impl;

import com.xhs.common.PageResult;
import com.xhs.common.enums.ResultCode;
import com.xhs.common.exception.BusinessException;
import com.xhs.dto.NoteDetailVO;
import com.xhs.entity.Favorite;
import com.xhs.entity.Note;
import com.xhs.interceptor.LoginInterceptor;
import com.xhs.mapper.FavoriteMapper;
import com.xhs.mapper.NoteMapper;
import com.xhs.mapper.NoteCollectionMapper;
import com.xhs.service.FavoriteService;
import com.xhs.service.NotificationService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class FavoriteServiceImpl implements FavoriteService {

    private final FavoriteMapper favoriteMapper;
    private final NoteMapper noteMapper;
    private final NoteCollectionMapper noteCollectionMapper;
    private final NotificationService notificationService;

    /**
     * 收藏/取消收藏（toggle）
     */
    @Override
    @Transactional
    public boolean toggle(Long noteId) {
        Long userId = LoginInterceptor.LOGIN_USER.get();

        // 检查笔记是否存在
        if (noteMapper.selectById(noteId) == null) {
            throw new BusinessException(ResultCode.NOTE_NOT_EXIST);
        }

        // 检查是否已收藏
        if (favoriteMapper.exists(userId, noteId) > 0) {
            // 已收藏 → 取消收藏
            favoriteMapper.delete(userId, noteId);
            return false;
        } else {
            // 未收藏 → 添加收藏
            Favorite favorite = new Favorite();
            favorite.setUserId(userId);
            favorite.setNoteId(noteId);
            favorite.setCreateTime(LocalDateTime.now());
            favoriteMapper.insert(favorite);

            // 通知笔记作者：有人收藏了你的笔记
            Note note = noteMapper.selectById(noteId);
            if (note != null && !note.getUserId().equals(userId)) {
                notificationService.createNotification(1, userId, note.getUserId(), noteId,
                        "收藏了你的笔记");
            }
            return true;
        }
    }

    /**
     * 检查是否已收藏
     */
    @Override
    public boolean isFavorited(Long noteId) {
        Long userId = LoginInterceptor.LOGIN_USER.get();
        return favoriteMapper.exists(userId, noteId) > 0;
    }

    /**
     * 获取当前用户的收藏笔记列表（分页）
     */
    @Override
    public PageResult<NoteDetailVO> myFavorites(int page, int size) {
        Long userId = LoginInterceptor.LOGIN_USER.get();
        PageHelper.startPage(page, size);
        List<NoteDetailVO> list = favoriteMapper.selectFavoriteNotesByUserId(userId);
        // 填充合集名称
        for (NoteDetailVO vo : list) {
            vo.setCollectionNames(noteCollectionMapper.selectCollectionNamesByNoteId(vo.getId()));
        }
        PageInfo<NoteDetailVO> pageInfo = new PageInfo<>(list);
        return PageResult.build(pageInfo.getTotal(), pageInfo.getList());
    }

    /**
     * 获取当前用户的收藏数
     */
    @Override
    public int getMyFavoriteCount() {
        Long userId = LoginInterceptor.LOGIN_USER.get();
        return favoriteMapper.countByUserId(userId);
    }
}
