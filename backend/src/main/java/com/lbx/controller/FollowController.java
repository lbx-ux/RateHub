package com.lbx.controller;

import com.lbx.common.result.Result;
import com.lbx.model.vo.UserVO;
import com.lbx.service.FollowService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "用户关注管理", description = "关注/取关用户、关注状态查询、我的关注/粉丝列表、共同关注等接口")
@RestController
@RequestMapping("/follow")
@RequiredArgsConstructor
public class FollowController {
    private final FollowService followService;

    @Operation(summary = "关注/取消关注用户", description = "更新关注关系并将关注数据同步至 Redis Set 以支持共同关注")
    @PutMapping("/{userId}/{isFollow}")
    public Result<Void> follow(
            @Parameter(description = "目标用户ID", example = "1", required = true) @PathVariable("userId") Long followUserId,
            @Parameter(description = "是否关注（true: 关注, false: 取关）", example = "true", required = true) @PathVariable Boolean isFollow) {
        followService.follow(followUserId, isFollow);
        return Result.success();
    }

    @Operation(summary = "查询是否关注目标用户", description = "判断当前登录用户是否已经关注了指定用户")
    @GetMapping("/or/not/{userId}")
    public Result<Boolean> isFollow(@Parameter(description = "目标用户ID", example = "1", required = true) @PathVariable("userId") Long followUserId) {
        return Result.success(followService.isFollow(followUserId));
    }

    @Operation(summary = "查询我的关注列表", description = "获取当前登录用户关注的所有用户列表")
    @GetMapping("/of/me")
    public Result<List<UserVO>> queryFollow() {
        return Result.success(followService.queryFollow());
    }

    @Operation(summary = "查询我的粉丝列表", description = "获取关注了当前登录用户的所有粉丝列表")
    @GetMapping("/fans/me")
    public Result<List<UserVO>> queryFans() {
        return Result.success(followService.queryFan());
    }

    @Operation(summary = "查询共同关注用户列表", description = "基于 Redis Set 求交集获取当前用户与目标用户的共同关注列表")
    @GetMapping("/common/{id}")
    public Result<List<UserVO>> queryCommon(@Parameter(description = "目标用户ID", example = "2", required = true) @PathVariable Long id) {
        return Result.success(followService.queryCommon(id));
    }
}
