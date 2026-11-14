package com.jiyi.modules.stats.controller;

import com.jiyi.common.Result;
import com.jiyi.modules.stats.StatsService;
import com.jiyi.modules.stats.dto.EmotionPoint;
import com.jiyi.modules.stats.dto.OverviewVO;
import com.jiyi.modules.stats.dto.ReviewReportVO;
import com.jiyi.modules.stats.dto.SourceShare;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "统计")
@RestController
@RequestMapping("/api/stats")
public class StatsController {

    private final StatsService statsService;

    public StatsController(StatsService statsService) {
        this.statsService = statsService;
    }

    @Operation(summary = "成长总览")
    @GetMapping("/overview")
    public Result<OverviewVO> overview() {
        return Result.ok(statsService.overview());
    }

    @Operation(summary = "情绪趋势")
    @GetMapping("/emotion-trend")
    public Result<List<EmotionPoint>> emotionTrend(@RequestParam(defaultValue = "30") int days) {
        return Result.ok(statsService.emotionTrend(days));
    }

    @Operation(summary = "成长来源分布")
    @GetMapping("/growth-source")
    public Result<List<SourceShare>> growthSource() {
        return Result.ok(statsService.growthSource());
    }

    @Operation(summary = "周/月复盘报告")
    @GetMapping("/report")
    public Result<ReviewReportVO> report(@RequestParam(defaultValue = "week") String period) {
        return Result.ok(statsService.report(period));
    }
}
