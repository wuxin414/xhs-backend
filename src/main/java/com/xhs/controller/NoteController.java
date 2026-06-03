package com.xhs.controller;

import com.xhs.common.PageResult;
import com.xhs.common.Result;
import com.xhs.dto.NoteCreateDTO;
import com.xhs.dto.NoteDetailVO;
import com.xhs.entity.Note;
import com.xhs.service.NoteService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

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
     * 笔记分页列表（瀑布流）
     */
    @GetMapping("/list")
    public Result<PageResult<NoteDetailVO>> list(@RequestParam(defaultValue = "1") int page,
                                                  @RequestParam(defaultValue = "10") int size) {
        PageResult<NoteDetailVO> pageResult = noteService.pageList(page, size);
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
}