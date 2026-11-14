package com.jiyi.modules.achievement.controller;

import com.jiyi.common.Result;
import com.jiyi.modules.achievement.AchievementService;
import com.jiyi.modules.achievement.dto.BadgeVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "成就徽章")
@RestController
@RequestMapping("/api/badges")
public class AchievementController {

    private final AchievementService achievementService;

    public AchievementController(AchievementService achievementService) {
        this.achievementService = achievementService;
    }

    @Operation(summary = "徽章墙（顺带结算新解锁的）")
    @GetMapping
    public Result<List<BadgeVO>> list() {
        return Result.ok(achievementService.refreshAndList());
    }
}
