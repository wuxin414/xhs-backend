package com.xhs.service.impl;

import com.xhs.common.PageResult;
import com.xhs.entity.Like;
import com.xhs.entity.Note;
import com.xhs.interceptor.LoginInterceptor;
import com.xhs.mapper.LikeMapper;
import com.xhs.mapper.NoteMapper;
import com.xhs.service.LikeService;
import com.xhs.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class LikeServiceImpl implements LikeService {

    private final LikeMapper likeMapper;
    private final NoteMapper noteMapper;
    private final NotificationService notificationService;

    /**
     * 点赞/取消点赞核心逻辑（@Transactional 事务保证原子性）
     *
     * 数据库 user_id + note_id 联合唯一索引防止重复点赞。
     * 并发场景下，重复插入会触发唯一约束异常，由全局异常处理器兜底。
     */
    @Override
    @Transactional
    public boolean toggle(Long noteId) {
        Long userId = LoginInterceptor.LOGIN_USER.get();

        // 查询是否已点赞
        Like exist = likeMapper.selectByUserAndNote(userId, noteId);

        if (exist == null) {
            // 未点赞 → 插入点赞记录 + 笔记点赞数 + 1
            Like like = new Like();
            like.setUserId(userId);
            like.setNoteId(noteId);
            like.setCreateTime(LocalDateTime.now());
            likeMapper.insert(like);

            noteMapper.updateLikeCount(noteId, 1);

            // 通知笔记作者：有人赞了你的笔记
            Note note = noteMapper.selectById(noteId);
            if (note != null && !note.getUserId().equals(userId)) {
                notificationService.createNotification(1, userId, note.getUserId(), noteId,
                        "赞了你的笔记");
            }
            return true;  // 已点赞
        } else {
            // 已点赞 → 删除点赞记录 + 笔记点赞数 - 1
            likeMapper.deleteByUserIdAndNoteId(userId, noteId);
            noteMapper.updateLikeCount(noteId, -1);
            return false; // 未点赞
        }
    }

    /**
     * 查询当前用户是否已点赞某笔记
     */
    @Override
    public boolean isLiked(Long noteId) {
        Long userId = LoginInterceptor.LOGIN_USER.get();
        Like exist = likeMapper.selectByUserAndNote(userId, noteId);
        return exist != null;
    }

    /**
     * 分页获取当前用户赞过的笔记列表
     */
    @Override
    public PageResult<Note> getLikedNotes(int page, int size) {
        Long userId = LoginInterceptor.LOGIN_USER.get();
        int offset = (page - 1) * size;
        List<Note> list = likeMapper.selectLikedNotesByUserId(userId, offset, size);
        int total = likeMapper.countByUserId(userId);
        return PageResult.build((long) total, list);
    }
}