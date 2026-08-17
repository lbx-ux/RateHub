package com.lbx.controller;

import cn.hutool.core.bean.BeanUtil;
import com.lbx.common.result.Result;
import com.lbx.common.result.ResultCode;
import com.lbx.model.dto.UserDTO;
import com.lbx.model.dto.UserInfoDTO;
import com.lbx.model.entity.User;
import com.lbx.model.qo.PasswordQO;
import com.lbx.model.qo.UserQO;
import com.lbx.model.qo.UserUpdateQO;
import com.lbx.model.vo.UserVO;
import com.lbx.service.UserInfoService;
import com.lbx.service.UserService;
import com.lbx.utils.UserHolder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
@Slf4j
public class UserController {
    private final UserService userService;
    private final UserInfoService userInfoService;

    //发送短信验证码
    @PostMapping("/code")
    public Result<Void> code(@RequestParam String phone){
        userService.code(phone);
        return Result.success();
    }

    //验证码或者密码登录
    @PostMapping("/login")
    public Result<String> login(@RequestBody UserQO userQO){
        String token=userService.login(userQO);
        return Result.success(token);
    }

    //获取当前登录的用户
    @GetMapping("/me")
    public Result<UserVO> me(){
        UserDTO userDTO = UserHolder.getUser();
        if(userDTO==null){
            return Result.error(ResultCode.UNAUTHORIZED);
        }
        UserVO userVO = BeanUtil.copyProperties(userDTO, UserVO.class);
        return Result.success(userVO);
    }

    //获取用户的详细信息
    @GetMapping("/info/{userId}")
    public Result<UserInfoDTO> info(@PathVariable Long userId){
        return Result.success(userInfoService.info(userId));
    }

    //退出登录
    @PostMapping("/logout")
    public Result<Void> logout(){
        userService.logout();
        return Result.success();
    }

    //修改密码
    @PutMapping("/password")
    public Result<Void> password(@Validated @RequestBody PasswordQO passwordQO){
        userService.password(passwordQO);
        return  Result.success();
    }

    //根据ID查询用户
     @GetMapping("/{id}")
     public Result<UserDTO> id(@PathVariable Long id){
         User user = userService.getById(id);
         UserDTO userDTO = BeanUtil.copyProperties(user, UserDTO.class);
         return Result.success(userDTO);
     }

     //更新用户的详细信息
    @PutMapping("/update")
    public Result<Void> update(@RequestBody UserUpdateQO userUpdateQO){
         userService.update(userUpdateQO);
         return Result.success();
    }

    //用户签到
    @PostMapping("/sign")
    public Result<Void> sign(){
        userService.sign();
        return Result.success();
    }

    @GetMapping("/sign/total")
    public Result<Long> total(){
        return Result.success(userService.total());
    }

    @GetMapping("/sign/count")
    public Result<Long> signCount(){
        return Result.success(userService.signCount());
    }

    @GetMapping("/sign/status")
    public Result<Boolean> signStatus() {
        return Result.success(userService.isSignToday());
    }
}
