package com.lbx.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

import java.time.LocalDate;

@Data
@Accessors(chain = true)
@Schema(description = "用户扩展详细信息传输对象")
public class UserInfoDTO {

    @Schema(description = "用户ID", example = "1")
    private Long userId;

    @Schema(description = "所在城市", example = "杭州")
    private String city;

    @Schema(description = "个人介绍", example = "热爱生活，记录美好日常")
    private String introduce;

    @Schema(description = "性别（0: 男, 1: 女）", example = "0")
    private Integer gender;

    @Schema(description = "生日", example = "2000-01-01")
    private LocalDate birthday;

}
