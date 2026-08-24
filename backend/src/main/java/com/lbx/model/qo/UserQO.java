package com.lbx.model.qo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "手机号/密码/验证码登录请求参数")
public class UserQO {
    @Schema(description = "手机号", example = "13800138000", requiredMode = Schema.RequiredMode.REQUIRED)
    private String phone;

    @Schema(description = "短信验证码（验证码登录时必填）", example = "123456")
    private String code;

    @Schema(description = "登录密码（密码登录时必填）", example = "123456")
    private String password;
}
