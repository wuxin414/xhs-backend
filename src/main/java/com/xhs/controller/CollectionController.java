package com.xhs.controller;

import com.xhs.common.Result;
import com.xhs.entity.NoteAlbum;
import com.xhs.service.CollectionService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/collection")
@RequiredArgsConstructor
public class CollectionController {

    private final CollectionService collectionService;

    /** 创建合集 */
    @PostMapping("/create")
    public Result<NoteAlbum> create(@RequestBody Map<String, String> body) {
        NoteAlbum noteAlbum = collectionService.create(
                body.get("name"),
                body.getOrDefault("description", "")
        );
        return Result.success(noteAlbum);
    }

    /** 编辑合集 */
    @PutMapping("/update/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody Map<String, String> body) {
        collectionService.update(id,
                body.get("name"),
                body.getOrDefault("description", "")
        );
        return Result.success();
    }

    /** 删除合集 */
    @DeleteMapping("/delete/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        collectionService.delete(id);
        return Result.success();
    }

    /** 获取当前用户的合集列表 */
    @GetMapping("/my-list")
    public Result<List<NoteAlbum>> myList() {
        return Result.success(collectionService.myCollections());
    }

    /** 将笔记添加到合集 */
    @PostMapping("/add-note")
    public Result<Void> addNote(@RequestBody Map<String, Long> body) {
        collectionService.addNote(body.get("noteId"), body.get("collectionId"));
        return Result.success();
    }

    /** 将笔记从合集中移除 */
    @PostMapping("/remove-note")
    public Result<Void> removeNote(@RequestBody Map<String, Long> body) {
        collectionService.removeNote(body.get("noteId"), body.get("collectionId"));
        return Result.success();
    }

    /** 获取笔记所属的合集ID列表 */
    @GetMapping("/note-collections/{noteId}")
    public Result<List<Long>> getNoteCollections(@PathVariable Long noteId) {
        return Result.success(collectionService.getCollectionIdsByNoteId(noteId));
    }
}
