package com.lbx.controller;

import com.lbx.common.result.Result;
import com.lbx.model.qo.BlogCommentQO;
import com.lbx.model.vo.BlogCommentVO;
import com.lbx.service.BlogCommentsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "日记评论管理", description = "发布日记评论与查询评论列表相关接口")
@RestController
@RequestMapping("/blog-comments")
@RequiredArgsConstructor
public class BlogCommentsController {
    private final BlogCommentsService blogCommentsService;

    @Operation(summary = "发表日记评论", description = "对指定探店日记发表评论或回复其他评论")
    @PostMapping
    public Result<Void> save(@RequestBody BlogCommentQO blogCommentQO) {
        blogCommentsService.savebc(blogCommentQO);
        return Result.success();
    }

    @Operation(summary = "查询日记评论列表", description = "根据日记ID查询该日记下的所有评论")
    @GetMapping
    public Result<List<BlogCommentVO>> findAll(@Parameter(description = "日记ID", example = "1", required = true) @RequestParam Long blogId) {
        return Result.success(blogCommentsService.findAll(blogId));
    }
}
