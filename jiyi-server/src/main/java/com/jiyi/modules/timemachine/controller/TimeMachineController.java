package com.jiyi.modules.timemachine.controller;

import com.jiyi.common.Result;
import com.jiyi.modules.record.dto.RecordVO;
import com.jiyi.modules.timemachine.TimeMachineService;
import com.jiyi.modules.timemachine.dto.DaySnapshotVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@Tag(name = "成长时光机")
@RestController
@RequestMapping("/api/timemachine")
public class TimeMachineController {

    private final TimeMachineService timeMachineService;

    public TimeMachineController(TimeMachineService timeMachineService) {
        this.timeMachineService = timeMachineService;
    }

    @Operation(summary = "某天的全景回溯")
    @GetMapping("/day")
    public Result<DaySnapshotVO> day(
            @RequestParam(required = false)
            @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate date) {
        return Result.ok(timeMachineService.day(date));
    }

    @Operation(summary = "去年今日")
    @GetMapping("/last-year-today")
    public Result<List<RecordVO>> lastYearToday() {
        return Result.ok(timeMachineService.lastYearToday());
    }
}
