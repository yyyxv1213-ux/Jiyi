package com.jiyi.modules.note.controller;

import com.jiyi.common.PageResult;
import com.jiyi.common.Result;
import com.jiyi.modules.note.NoteService;
import com.jiyi.modules.note.dto.NoteQuery;
import com.jiyi.modules.note.dto.NoteRequest;
import com.jiyi.modules.note.dto.NoteVO;
import com.jiyi.modules.note.dto.PublishRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "笔记")
@RestController
@RequestMapping("/api/notes")
public class NoteController {

    private final NoteService noteService;

    public NoteController(NoteService noteService) {
        this.noteService = noteService;
    }

    @Operation(summary = "笔记列表（支持按笔记本、关键词、状态筛选）")
    @GetMapping
    public Result<PageResult<NoteVO>> page(NoteQuery query) {
        return Result.ok(noteService.page(query));
    }

    @Operation(summary = "笔记详情")
    @GetMapping("/{id}")
    public Result<NoteVO> detail(@PathVariable Long id) {
        return Result.ok(noteService.detail(id));
    }

    @Operation(summary = "新建笔记")
    @PostMapping
    public Result<Long> create(@Validated @RequestBody NoteRequest request) {
        return Result.ok(noteService.create(request));
    }

    @Operation(summary = "保存笔记")
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @Validated @RequestBody NoteRequest request) {
        noteService.update(id, request);
        return Result.ok();
    }

    @Operation(summary = "删除笔记")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        noteService.delete(id);
        return Result.ok();
    }

    @Operation(summary = "置顶/取消置顶")
    @PutMapping("/{id}/pin")
    public Result<Void> pin(@PathVariable Long id, @RequestParam Integer pinned) {
        noteService.togglePin(id, pinned);
        return Result.ok();
    }

    @Operation(summary = "发布笔记，可选同步生成成长记录")
    @PutMapping("/{id}/publish")
    public Result<Long> publish(@PathVariable Long id, @RequestBody PublishRequest request) {
        return Result.ok(noteService.publish(id, request));
    }
}
