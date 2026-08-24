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
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Tag(name = "用户管理", description = "用户注册登录、个人资料、修改密码、签到统计等接口")
@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
@Slf4j
public class UserController {
    private final UserService userService;
    private final UserInfoService userInfoService;

    @Operation(summary = "发送短信验证码", description = "向指定手机号发送短信验证码并缓存至 Redis，有效期5分钟")
    @PostMapping("/code")
    public Result<Void> code(@Parameter(description = "手机号", example = "13800138000", required = true) @RequestParam String phone) {
        userService.code(phone);
        return Result.success();
    }

    @Operation(summary = "用户登录/注册", description = "支持手机验证码登录或密码登录；首次登录自动注册并返回 Token")
    @PostMapping("/login")
    public Result<String> login(@RequestBody UserQO userQO) {
        String token = userService.login(userQO);
        return Result.success(token);
    }

    @Operation(summary = "获取当前登录用户信息", description = "获取当前登录用户的基本信息（昵称、头像）")
    @GetMapping("/me")
    public Result<UserVO> me() {
        UserDTO userDTO = UserHolder.getUser();
        if (userDTO == null) {
            return Result.error(ResultCode.UNAUTHORIZED);
        }
        UserVO userVO = BeanUtil.copyProperties(userDTO, UserVO.class);
        return Result.success(userVO);
    }

    @Operation(summary = "获取用户详细资料", description = "根据用户ID获取详细资料（城市、简介、性别、生日等）")
    @GetMapping("/info/{userId}")
    public Result<UserInfoDTO> info(@Parameter(description = "用户ID", example = "1", required = true) @PathVariable Long userId) {
        return Result.success(userInfoService.info(userId));
    }

    @Operation(summary = "退出登录", description = "注销当前登录状态并从 Redis 中清除用户 Token")
    @PostMapping("/logout")
    public Result<Void> logout() {
        userService.logout();
        return Result.success();
    }

    @Operation(summary = "修改登录密码", description = "校验旧密码并更新为新密码")
    @PutMapping("/password")
    public Result<Void> password(@Validated @RequestBody PasswordQO passwordQO) {
        userService.password(passwordQO);
        return Result.success();
    }

    @Operation(summary = "根据ID查询用户基本信息", description = "根据指定用户ID获取用户昵称和头像等信息")
    @GetMapping("/{id}")
    public Result<UserDTO> id(@Parameter(description = "用户ID", example = "1", required = true) @PathVariable Long id) {
        User user = userService.getById(id);
        UserDTO userDTO = BeanUtil.copyProperties(user, UserDTO.class);
        return Result.success(userDTO);
    }

    @Operation(summary = "更新个人详细资料", description = "更新当前登录用户的昵称、头像、简介、城市、生日等信息")
    @PutMapping("/update")
    public Result<Void> update(@RequestBody UserUpdateQO userUpdateQO) {
        userService.update(userUpdateQO);
        return Result.success();
    }

    @Operation(summary = "用户今日签到", description = "基于 Redis BitMap 进行每日签到记录")
    @PostMapping("/sign")
    public Result<Void> sign() {
        userService.sign();
        return Result.success();
    }

    @Operation(summary = "查询本月累计签到天数", description = "统计当前登录用户本月已签到的总天数")
    @GetMapping("/sign/total")
    public Result<Long> total() {
        return Result.success(userService.total());
    }

    @Operation(summary = "查询截至今日连续签到天数", description = "从今日开始往前计算连续签到天数")
    @GetMapping("/sign/count")
    public Result<Long> signCount() {
        return Result.success(userService.signCount());
    }

    @Operation(summary = "查询今日签到状态", description = "判断当前登录用户今日是否已经签到")
    @GetMapping("/sign/status")
    public Result<Boolean> signStatus() {
        return Result.success(userService.isSignToday());
    }
}
