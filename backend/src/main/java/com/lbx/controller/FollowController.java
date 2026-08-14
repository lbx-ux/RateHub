package com.lbx.controller;

import com.lbx.common.result.Result;
import com.lbx.model.vo.UserVO;
import com.lbx.service.FollowService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/follow")
@RequiredArgsConstructor
public class FollowController {
    private final FollowService followService;

    @PutMapping("/{userId}/{isFollow}")
    public Result<Void> follow(@PathVariable("userId") Long followUserId,
                               @PathVariable Boolean isFollow){
        followService.follow(followUserId,isFollow);
        return Result.success();
    }

    @GetMapping("/or/not/{userId}")
    public Result<Boolean> isFollow(@PathVariable("userId") Long  followUserId){
        return Result.success(followService.isFollow(followUserId));
    }

    @GetMapping("/of/me")
    public Result<List<UserVO>> queryFollow(){
        return Result.success(followService.queryFollow());
    }

    @GetMapping("/fans/me")
    public Result<List<UserVO>> queryFans(){
        return Result.success(followService.queryFan());
    }

    @GetMapping("/common/{id}")
    public Result<List<UserVO>> queryCommon(@PathVariable Long id){
        return Result.success(followService.queryCommon(id));
    }

}
