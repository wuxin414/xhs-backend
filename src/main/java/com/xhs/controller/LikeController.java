package com.xhs.controller;

import com.xhs.common.Result;
import com.xhs.service.LikeService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/like")
@RequiredArgsConstructor
public class LikeController {

    private final LikeService likeService;

    /**
     * 点赞/取消点赞（toggle）
     */
    @PostMapping("/toggle/{noteId}")
    public Result<Map<String, Object>> toggle(@PathVariable Long noteId) {
        boolean liked = likeService.toggle(noteId);
        Map<String, Object> map = new HashMap<>();
        map.put("liked", liked);
        return Result.success(map);
    }

    /**
     * 查询当前用户是否已点赞
     */
    @GetMapping("/status/{noteId}")
    public Result<Map<String, Object>> status(@PathVariable Long noteId) {
        boolean liked = likeService.isLiked(noteId);
        Map<String, Object> map = new HashMap<>();
        map.put("liked", liked);
        return Result.success(map);
    }
}