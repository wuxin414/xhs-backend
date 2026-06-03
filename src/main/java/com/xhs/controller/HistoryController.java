package com.xhs.controller;

import com.xhs.common.PageResult;
import com.xhs.common.Result;
import com.xhs.dto.NoteDetailVO;
import com.xhs.service.HistoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/history")
@RequiredArgsConstructor
public class HistoryController {

    private final HistoryService historyService;

    /**
     * 记录浏览（每次打开笔记详情时调用）
     */
    @PostMapping("/record/{noteId}")
    public Result<Void> record(@PathVariable Long noteId) {
        historyService.record(noteId);
        return Result.success();
    }

    /**
     * 分页获取当前用户的浏览记录列表
     */
    @GetMapping("/my-list")
    public Result<PageResult<NoteDetailVO>> myList(@RequestParam(defaultValue = "1") int page,
                                                    @RequestParam(defaultValue = "10") int size) {
        PageResult<NoteDetailVO> result = historyService.getHistoryNotes(page, size);
        return Result.success(result);
    }
}
