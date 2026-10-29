package com.jiyi.modules.record.controller;

import com.jiyi.common.PageResult;
import com.jiyi.common.Result;
import com.jiyi.modules.record.RecordService;
import com.jiyi.modules.record.dto.HeatmapCell;
import com.jiyi.modules.record.dto.RecordQuery;
import com.jiyi.modules.record.dto.RecordRequest;
import com.jiyi.modules.record.dto.RecordVO;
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

@Tag(name = "成长记录")
@RestController
@RequestMapping("/api/records")
public class RecordController {

    private final RecordService recordService;

    public RecordController(RecordService recordService) {
        this.recordService = recordService;
    }

    @Operation(summary = "新增记录")
    @PostMapping
    public Result<Long> create(@Validated @RequestBody RecordRequest request) {
        return Result.ok(recordService.create(request));
    }

    @Operation(summary = "记录时间线（支持标签/情绪/月份筛选）")
    @GetMapping
    public Result<PageResult<RecordVO>> page(RecordQuery query) {
        return Result.ok(recordService.page(query));
    }

    @Operation(summary = "记录详情")
    @GetMapping("/{id}")
    public Result<RecordVO> detail(@PathVariable Long id) {
        return Result.ok(recordService.detail(id));
    }

    @Operation(summary = "近一年成长热力图")
    @GetMapping("/heatmap")
    public Result<List<HeatmapCell>> heatmap() {
        return Result.ok(recordService.heatmap());
    }

    @Operation(summary = "编辑记录")
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @Validated @RequestBody RecordRequest request) {
        recordService.update(id, request);
        return Result.ok();
    }

    @Operation(summary = "删除记录")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        recordService.delete(id);
        return Result.ok();
    }
}
