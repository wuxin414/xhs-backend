package com.xhs.controller;

import com.xhs.common.PageResult;
import com.xhs.common.Result;
import com.xhs.dto.NoteCreateDTO;
import com.xhs.dto.NoteDetailVO;
import com.xhs.service.NoteService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/note")
@RequiredArgsConstructor
public class NoteController {

    private final NoteService noteService;

    /**
     * 发布笔记
     */
    @PostMapping("/publish")
    public Result<Void> publish(@RequestBody NoteCreateDTO dto) {
        noteService.publish(dto);
        return Result.success();
    }

    /**
     * 笔记分页列表（瀑布流）—— 发现页
     */
    @GetMapping("/list")
    public Result<PageResult<NoteDetailVO>> list(@RequestParam(defaultValue = "1") int page,
                                                  @RequestParam(defaultValue = "10") int size) {
        PageResult<NoteDetailVO> pageResult = noteService.pageList(page, size);
        return Result.success(pageResult);
    }

    /**
     * 关注用户的笔记分页列表 —— 关注页
     */
    @GetMapping("/following")
    public Result<PageResult<NoteDetailVO>> following(@RequestParam(defaultValue = "1") int page,
                                                       @RequestParam(defaultValue = "10") int size) {
        PageResult<NoteDetailVO> pageResult = noteService.followingNotes(page, size);
        return Result.success(pageResult);
    }

    /**
     * 笔记详情：关联发布人昵称头像
     */
    @GetMapping("/detail/{id}")
    public Result<NoteDetailVO> detail(@PathVariable Long id) {
        NoteDetailVO detail = noteService.detail(id);
        return Result.success(detail);
    }

    /**
     * 搜索笔记：根据关键词模糊匹配标题和内容，分页返回
     */
    @GetMapping("/search")
    public Result<PageResult<NoteDetailVO>> search(@RequestParam String keyword,
                                                    @RequestParam(defaultValue = "1") int page,
                                                    @RequestParam(defaultValue = "10") int size) {
        PageResult<NoteDetailVO> pageResult = noteService.search(keyword, page, size);
        return Result.success(pageResult);
    }

    /**
     * 获取当前用户的笔记列表（支持按可见性筛选：-1=全部, 0=公开, 1=私密）
     */
    @GetMapping("/my-list")
    public Result<PageResult<NoteDetailVO>> myList(@RequestParam(defaultValue = "1") int page,
                                                    @RequestParam(defaultValue = "10") int size,
                                                    @RequestParam(required = false) Integer visibility) {
        PageResult<NoteDetailVO> pageResult = noteService.myNotes(page, size, visibility);
        return Result.success(pageResult);
    }

    /**
     * 按合集ID获取笔记列表
     */
    @GetMapping("/my-list-by-collection")
    public Result<PageResult<NoteDetailVO>> myListByCollection(@RequestParam(defaultValue = "1") int page,
                                                                @RequestParam(defaultValue = "10") int size,
                                                                @RequestParam Long collectionId) {
        PageResult<NoteDetailVO> pageResult = noteService.myNotesByCollection(page, size, collectionId);
        return Result.success(pageResult);
    }

    /**
     * 设置笔记可见性（公开/私密）
     */
    @PutMapping("/visibility/{id}")
    public Result<Void> setVisibility(@PathVariable Long id, @RequestBody Map<String, Integer> body) {
        noteService.setVisibility(id, body.get("visibility"));
        return Result.success();
    }

    /**
     * 获取当前用户的笔记统计（公开数、私密数、合集数）
     */
    @GetMapping("/my-stats")
    public Result<Map<String, Integer>> myStats() {
        int[] stats = noteService.getMyNoteStats();
        return Result.success(Map.of("publicCount", stats[0], "privateCount", stats[1], "collectionCount", stats[2]));
    }

    /**
     * 获取某用户的公开笔记列表（查看他人主页用）
     */
    @GetMapping("/user-list/{userId}")
    public Result<PageResult<NoteDetailVO>> userPublicNotes(@PathVariable Long userId,
                                                             @RequestParam(defaultValue = "1") int page,
                                                             @RequestParam(defaultValue = "10") int size) {
        PageResult<NoteDetailVO> result = noteService.userPublicNotes(userId, page, size);
        return Result.success(result);
    }

    /**
     * 统计某用户的公开笔记数量
     */
    @GetMapping("/user-public-count/{userId}")
    public Result<Integer> userPublicCount(@PathVariable Long userId) {
        int count = noteService.countUserPublicNotes(userId);
        return Result.success(count);
    }
}