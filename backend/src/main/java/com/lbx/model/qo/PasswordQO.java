package com.lbx.model.qo;

import com.lbx.common.constant.RegexPatterns;
import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class PasswordQO {
    @NotBlank(message = "旧密码不能为空")
    private String oldPassword;

    @NotBlank(message = "新密码不能为空")
    @Pattern(regexp = RegexPatterns.PASSWORD_REGEX,message = "密码请在4-10位之间")
    private String newPassword;
}
