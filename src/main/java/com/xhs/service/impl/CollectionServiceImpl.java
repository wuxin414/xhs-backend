package com.xhs.service.impl;

import com.xhs.common.enums.ResultCode;
import com.xhs.common.exception.BusinessException;
import com.xhs.entity.NoteAlbum;
import com.xhs.entity.Note;
import com.xhs.entity.NoteCollection;
import com.xhs.interceptor.LoginInterceptor;
import com.xhs.mapper.CollectionMapper;
import com.xhs.mapper.NoteCollectionMapper;
import com.xhs.mapper.NoteMapper;
import com.xhs.service.CollectionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CollectionServiceImpl implements CollectionService {

    private final CollectionMapper collectionMapper;
    private final NoteCollectionMapper noteCollectionMapper;
    private final NoteMapper noteMapper;

    @Override
    public NoteAlbum create(String name, String description) {
        Long userId = LoginInterceptor.LOGIN_USER.get();
        if (!StringUtils.hasText(name)) {
            throw new BusinessException(ResultCode.PARAM_ERROR);
        }

        NoteAlbum noteAlbum = new NoteAlbum();
        noteAlbum.setUserId(userId);
        noteAlbum.setName(name.trim());
        noteAlbum.setDescription(description);
        noteAlbum.setStatus(0);
        noteAlbum.setNoteCount(0);
        noteAlbum.setCreateTime(LocalDateTime.now());
        noteAlbum.setUpdateTime(LocalDateTime.now());

        collectionMapper.insert(noteAlbum);
        return noteAlbum;
    }

    @Override
    public void update(Long id, String name, String description) {
        Long userId = LoginInterceptor.LOGIN_USER.get();
        NoteAlbum noteAlbum = collectionMapper.selectById(id);
        if (noteAlbum == null) {
            throw new BusinessException(ResultCode.NOTE_NOT_EXIST);
        }
        if (!noteAlbum.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.FORBIDDEN);
        }

        noteAlbum.setName(name);
        noteAlbum.setDescription(description);
        noteAlbum.setUpdateTime(LocalDateTime.now());
        collectionMapper.update(noteAlbum);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Long userId = LoginInterceptor.LOGIN_USER.get();
        NoteAlbum noteAlbum = collectionMapper.selectById(id);
        if (noteAlbum == null) {
            throw new BusinessException(ResultCode.NOTE_NOT_EXIST);
        }
        if (!noteAlbum.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.FORBIDDEN);
        }

        collectionMapper.updateStatus(id, 1);
        noteCollectionMapper.deleteByCollectionId(id);
    }

    @Override
    public List<NoteAlbum> myCollections() {
        Long userId = LoginInterceptor.LOGIN_USER.get();
        return collectionMapper.selectByUserId(userId);
    }

    @Override
    @Transactional
    public void addNote(Long noteId, Long collectionId) {
        Long userId = LoginInterceptor.LOGIN_USER.get();

        // 校验笔记存在且属于当前用户
        Note note = noteMapper.selectById(noteId);
        if (note == null || note.getStatus() != 0) {
            throw new BusinessException(ResultCode.NOTE_NOT_EXIST);
        }
        if (!note.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.FORBIDDEN);
        }

        // 校验合集存在且属于当前用户
        NoteAlbum noteAlbum = collectionMapper.selectById(collectionId);
        if (noteAlbum == null) {
            throw new BusinessException(ResultCode.NOTE_NOT_EXIST);
        }
        if (!noteAlbum.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.FORBIDDEN);
        }

        // 检查是否已添加
        if (noteCollectionMapper.exists(noteId, collectionId) > 0) {
            return;
        }

        NoteCollection nc = new NoteCollection();
        nc.setNoteId(noteId);
        nc.setCollectionId(collectionId);
        nc.setCreateTime(LocalDateTime.now());
        noteCollectionMapper.insert(nc);

        collectionMapper.updateNoteCount(collectionId, 1);
    }

    @Override
    @Transactional
    public void removeNote(Long noteId, Long collectionId) {
        Long userId = LoginInterceptor.LOGIN_USER.get();

        Note note = noteMapper.selectById(noteId);
        if (note == null || !note.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.FORBIDDEN);
        }

        int deleted = noteCollectionMapper.delete(noteId, collectionId);
        if (deleted > 0) {
            collectionMapper.updateNoteCount(collectionId, -1);
        }
    }

    @Override
    public List<Long> getCollectionIdsByNoteId(Long noteId) {
        return noteCollectionMapper.selectCollectionIdsByNoteId(noteId);
    }
}
