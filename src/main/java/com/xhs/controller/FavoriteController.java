package com.xhs.controller;

import com.xhs.common.PageResult;
import com.xhs.common.Result;
import com.xhs.dto.NoteDetailVO;
import com.xhs.service.FavoriteService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/favorite")
@RequiredArgsConstructor
public class FavoriteController {

    private final FavoriteService favoriteService;

    /**
     * 收藏/取消收藏笔记（toggle）
     */
    @PostMapping("/toggle/{noteId}")
    public Result<Map<String, Boolean>> toggle(@PathVariable Long noteId) {
        boolean favorited = favoriteService.toggle(noteId);
        return Result.success(Map.of("favorited", favorited));
    }

    /**
     * 检查是否已收藏
     */
    @GetMapping("/status/{noteId}")
    public Result<Map<String, Boolean>> status(@PathVariable Long noteId) {
        boolean favorited = favoriteService.isFavorited(noteId);
        return Result.success(Map.of("favorited", favorited));
    }

    /**
     * 获取当前用户的收藏笔记列表（分页）
     */
    @GetMapping("/my-list")
    public Result<PageResult<NoteDetailVO>> myList(@RequestParam(defaultValue = "1") int page,
                                                    @RequestParam(defaultValue = "10") int size) {
        PageResult<NoteDetailVO> pageResult = favoriteService.myFavorites(page, size);
        return Result.success(pageResult);
    }

    /**
     * 获取当前用户的收藏数
     */
    @GetMapping("/count")
    public Result<Map<String, Integer>> count() {
        int count = favoriteService.getMyFavoriteCount();
        return Result.success(Map.of("count", count));
    }
}
