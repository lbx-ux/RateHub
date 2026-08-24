package com.lbx.controller;

import com.lbx.common.result.Result;
import com.lbx.model.qo.BlogQO;
import com.lbx.model.vo.BlogOfMe;
import com.lbx.model.vo.BlogVO;
import com.lbx.model.vo.ScrollResult;
import com.lbx.model.vo.UserVO;
import com.lbx.service.BlogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "探店日记管理", description = "日记流、详情、发布、点赞与关注流 Feed 相关接口")
@RestController
@RequestMapping("/blog")
@RequiredArgsConstructor
public class BlogController {
    private final BlogService blogService;

    @Operation(summary = "查询热门日记列表", description = "分页查询热门探店日记")
    @GetMapping("/hot")
    public Result<List<BlogVO>> hot(@Parameter(description = "页码", example = "1", required = true) @RequestParam Integer current) {
        return Result.success(blogService.hot(current));
    }

    @Operation(summary = "点赞/取消点赞日记", description = "基于 Redis ZSet 实现点赞与取消点赞，记录点赞时间并同步点赞数")
    @PutMapping("/like/{id}")
    public Result<Void> like(@Parameter(description = "日记ID", example = "1", required = true) @PathVariable Integer id) {
        blogService.like(id);
        return Result.success();
    }

    @Operation(summary = "查询日记点赞用户列表", description = "获取点赞时间最早的前5名点赞用户")
    @GetMapping("/likes/{id}")
    public Result<List<UserVO>> likes(@Parameter(description = "日记ID", example = "1", required = true) @PathVariable Integer id) {
        return Result.success(blogService.likes(id));
    }

    @Operation(summary = "查询探店日记详情", description = "根据日记ID查询日记详情，包含发布者信息及当前用户点赞状态")
    @GetMapping("/{id}")
    public Result<BlogVO> blog(@Parameter(description = "日记ID", example = "1", required = true) @PathVariable Integer id) {
        return Result.success(blogService.blog(id));
    }

    @Operation(summary = "发布探店日记", description = "保存探店日记并推送到所有粉丝的 Feed 收件箱")
    @PostMapping
    public Result<Void> postBlog(@RequestBody BlogQO blogQO) {
        blogService.postBlog(blogQO);
        return Result.success();
    }

    @Operation(summary = "分页查询当前登录用户的日记", description = "获取当前登录用户发布的所有探店日记")
    @GetMapping("/of/me")
    public Result<List<BlogOfMe>> me(@Parameter(description = "页码", example = "1") @RequestParam(defaultValue = "1") Integer current) {
        return Result.success(blogService.me(current));
    }

    @Operation(summary = "分页查询指定用户的日记", description = "获取指定用户发布的所有探店日记")
    @GetMapping("/of/user")
    public Result<List<BlogOfMe>> user(
            @Parameter(description = "页码", example = "1") @RequestParam(defaultValue = "1") Integer current,
            @Parameter(description = "用户ID", example = "1", required = true) @RequestParam Long id) {
        return Result.success(blogService.user(current, id));
    }

    @Operation(summary = "删除探店日记", description = "删除日记并从所有粉丝的 Feed 收件箱中移除")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@Parameter(description = "日记ID", example = "1", required = true) @PathVariable Integer id) {
        return Result.success(blogService.delete(id));
    }

    @Operation(summary = "滚动分页查询关注流 Feed", description = "基于 Redis ZSet 滚动分页拉取当前用户关注的博主发布的最新日记")
    @GetMapping("/of/follow")
    public Result<ScrollResult> queryBlogOfFollow(
            @Parameter(description = "上一次查询的最小时间戳（作为游标）", example = "1724500000000", required = true) @RequestParam("lastId") Long max,
            @Parameter(description = "偏移量（与 minTime 相同的数量）", example = "0") @RequestParam(defaultValue = "0") Integer offset) {
        return Result.success(blogService.queryBlogOfFollow(max, offset));
    }
}
