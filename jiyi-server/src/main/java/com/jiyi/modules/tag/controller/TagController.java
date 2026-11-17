package com.jiyi.modules.tag.controller;

import com.jiyi.common.Result;
import com.jiyi.modules.tag.TagService;
import com.jiyi.modules.tag.dto.TagAggregateVO;
import com.jiyi.modules.tag.dto.TagCloudItem;
import com.jiyi.modules.tag.dto.TagRequest;
import com.jiyi.modules.tag.dto.TagVO;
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

import java.util.List;

@Tag(name = "标签")
@RestController
@RequestMapping("/api/tags")
public class TagController {

    private final TagService tagService;

    public TagController(TagService tagService) {
        this.tagService = tagService;
    }

    @Operation(summary = "标签列表")
    @GetMapping
    public Result<List<TagVO>> list() {
        return Result.ok(tagService.list());
    }

    @Operation(summary = "标签云（按使用次数排序）")
    @GetMapping("/cloud")
    public Result<List<TagCloudItem>> cloud() {
        return Result.ok(tagService.cloud());
    }

    @Operation(summary = "标签聚合：记录 + 笔记 + 待办")
    @GetMapping("/{id}/aggregate")
    public Result<TagAggregateVO> aggregate(@PathVariable Long id,
                                            @RequestParam(defaultValue = "20") int limit) {
        return Result.ok(tagService.aggregate(id, limit));
    }

    @Operation(summary = "新建标签")
    @PostMapping
    public Result<Long> create(@Validated @RequestBody TagRequest request) {
        return Result.ok(tagService.create(request));
    }

    @Operation(summary = "编辑标签")
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @Validated @RequestBody TagRequest request) {
        tagService.update(id, request);
        return Result.ok();
    }

    @Operation(summary = "删除标签（连带清关联）")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        tagService.delete(id);
        return Result.ok();
    }
}
