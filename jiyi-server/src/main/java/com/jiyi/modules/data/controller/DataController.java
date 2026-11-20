package com.jiyi.modules.data.controller;

import com.jiyi.common.Result;
import com.jiyi.modules.data.DataService;
import com.jiyi.modules.data.dto.BackupVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Tag(name = "数据管理")
@RestController
@RequestMapping("/api/data")
public class DataController {

    private final DataService dataService;

    public DataController(DataService dataService) {
        this.dataService = dataService;
    }

    @Operation(summary = "导出全部数据（JSON）")
    @GetMapping("/export/json")
    public Result<BackupVO> exportJson() {
        return Result.ok(dataService.export());
    }

    @Operation(summary = "导出笔记（Markdown）")
    @GetMapping("/export/markdown")
    public ResponseEntity<byte[]> exportMarkdown() {
        String content = dataService.exportMarkdown();
        String fileName = encodeFileName("迹忆笔记导出.md");
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''" + fileName)
                .contentType(MediaType.parseMediaType("text/markdown;charset=UTF-8"))
                .body(content.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * 中文文件名要编码，不然某些浏览器会乱码或者直接下载失败。
     * URLEncoder.encode 声明了受检异常，这里包一层不至于让 controller 满屏 try-catch。
     */
    private String encodeFileName(String name) {
        try {
            return URLEncoder.encode(name, StandardCharsets.UTF_8.name());
        } catch (Exception e) {
            return "jiyi-notes.md";
        }
    }

    @Operation(summary = "导入备份（覆盖当前数据）")
    @PostMapping("/import")
    public Result<Void> importData(@RequestBody BackupVO backup) {
        dataService.importData(backup);
        return Result.ok();
    }

    @Operation(summary = "清空当前账号全部数据")
    @DeleteMapping("/all")
    public Result<Void> clearAll() {
        dataService.clearAllData();
        return Result.ok();
    }
}
