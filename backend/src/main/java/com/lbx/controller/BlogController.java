package com.lbx.controller;

import com.lbx.common.result.Result;
import com.lbx.model.entity.Blog;
import com.lbx.model.qo.BlogQO;
import com.lbx.model.vo.BlogOfMe;
import com.lbx.model.vo.BlogVO;
import com.lbx.model.vo.ScrollResult;
import com.lbx.model.vo.UserVO;
import com.lbx.service.BlogService;
import lombok.RequiredArgsConstructor;
import org.apache.ibatis.annotations.Delete;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/blog")
@RequiredArgsConstructor
public class BlogController {
    private final BlogService blogService;

    @GetMapping("/hot")
    public Result<List<Blog>> hot(@RequestParam Integer current){
        return Result.success(blogService.hot(current));
    }

    @PutMapping("/like/{id}")
    public Result<Void> like(@PathVariable Integer id){
        blogService.like(id);
        return  Result.success();
    }

    @GetMapping("/likes/{id}")
    public Result<List<UserVO>> likes(@PathVariable Integer id){
        return Result.success(blogService.likes(id));
    }

    @GetMapping("/{id}")
    public Result<BlogVO> blog(@PathVariable Integer id){
        return Result.success(blogService.blog(id));
    }

    @PostMapping
    public Result<Void> postBlog(@RequestBody BlogQO blogQO){
        blogService.postBlog(blogQO);
        return Result.success();
    }

    @GetMapping("/of/me")
    public Result<List<BlogOfMe>> me(@RequestParam(defaultValue = "1") Integer current){
        return Result.success(blogService.me(current));
    }

    @GetMapping("/of/user")
    public Result<List<BlogOfMe>> user(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam Long id){
        return Result.success(blogService.user(current,id));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Integer id){
        return Result.success(blogService.delete(id));
    }

    @GetMapping("/of/follow")
    public Result<ScrollResult> queryBlogOfFollow(@RequestParam("lastId") Long max,
                                                  @RequestParam(defaultValue = "0") Integer offset){
        return Result.success(blogService.queryBlogOfFollow(max, offset));
    }
}
