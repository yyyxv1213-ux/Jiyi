package com.jiyi.modules.note.controller;

import com.jiyi.common.Result;
import com.jiyi.modules.note.NoteBookService;
import com.jiyi.modules.note.dto.NoteBookRequest;
import com.jiyi.modules.note.dto.NoteBookVO;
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
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "笔记本")
@RestController
@RequestMapping("/api/notebooks")
public class NoteBookController {

    private final NoteBookService noteBookService;

    public NoteBookController(NoteBookService noteBookService) {
        this.noteBookService = noteBookService;
    }

    @Operation(summary = "笔记本列表（带篇数）")
    @GetMapping
    public Result<List<NoteBookVO>> list() {
        return Result.ok(noteBookService.list());
    }

    @Operation(summary = "新建笔记本")
    @PostMapping
    public Result<Long> create(@Validated @RequestBody NoteBookRequest request) {
        return Result.ok(noteBookService.create(request));
    }

    @Operation(summary = "重命名笔记本")
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @Validated @RequestBody NoteBookRequest request) {
        noteBookService.update(id, request);
        return Result.ok();
    }

    @Operation(summary = "删除笔记本")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        noteBookService.delete(id);
        return Result.ok();
    }
}
