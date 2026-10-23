package com.jiyi.modules.user.controller;

import com.jiyi.common.Result;
import com.jiyi.modules.user.UserService;
import com.jiyi.modules.user.dto.ProfileRequest;
import com.jiyi.modules.user.dto.ProfileVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "个人中心")
@RestController
@RequestMapping("/api/user")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @Operation(summary = "获取个人资料")
    @GetMapping("/profile")
    public Result<ProfileVO> profile() {
        return Result.ok(userService.getProfile());
    }

    @Operation(summary = "更新个人资料")
    @PutMapping("/profile")
    public Result<Void> updateProfile(@Validated @RequestBody ProfileRequest request) {
        userService.updateProfile(request);
        return Result.ok();
    }
}
