package com.lbx.controller;

import com.lbx.common.result.Result;
import com.lbx.model.entity.BlogComments;
import com.lbx.model.qo.BlogCommentQO;
import com.lbx.model.vo.BlogCommentVO;
import com.lbx.service.BlogCommentsService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/blog-comments")
@RequiredArgsConstructor
public class BlogCommentsController {
    private final BlogCommentsService blogCommentsService;

    @PostMapping
    public Result<Void> save(@RequestBody BlogCommentQO blogCommentQO){
        blogCommentsService.savebc(blogCommentQO);
        return Result.success();
    }

    @GetMapping
    public Result<List<BlogCommentVO>> findAll(@RequestParam Long blogId){
        return Result.success(blogCommentsService.findAll(blogId));
    }
}
