package com.lbx.model.qo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;

@Data
@Schema(description = "修改个人资料参数")
public class UserUpdateQO {
    @Schema(description = "出生日期", example = "2000-01-01")
    private LocalDate birthday;

    @Schema(description = "个人简介", example = "热爱美食与分享的探店达人")
    private String introduce;

    @Schema(description = "所在城市", example = "杭州")
    private String city;

    @Schema(description = "性别（0: 男, 1: 女）", example = "0")
    private String gender;

    @Schema(description = "头像图片地址", example = "http://localhost:9000/ratehub/avatar/example.jpg")
    private String icon;

    @Schema(description = "用户昵称", example = "RateHub_user")
    private String nickName;
}
