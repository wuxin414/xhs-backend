package com.xhs.controller;

import com.xhs.common.Result;
import com.xhs.dto.CommentCreateDTO;
import com.xhs.dto.CommentVO;
import com.xhs.service.CommentService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/comment")
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;

    /**
     * 发布评论（一级评论 或 子回复）
     */
    @PostMapping("/publish")
    public Result<Void> publish(@RequestBody CommentCreateDTO dto) {
        commentService.publish(dto);
        return Result.success();
    }

    /**
     * 逻辑删除评论
     */
    @DeleteMapping("/delete/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        commentService.delete(id);
        return Result.success();
    }

    /**
     * 笔记评论列表（一级评论 + 子回复树形结构）
     */
    @GetMapping("/list/{noteId}")
    public Result<List<CommentVO>> list(@PathVariable Long noteId) {
        List<CommentVO> list = commentService.listByNoteId(noteId);
        return Result.success(list);
    }
}