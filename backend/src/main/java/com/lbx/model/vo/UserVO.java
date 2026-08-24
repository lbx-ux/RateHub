package com.lbx.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "用户视图对象（用于点赞列表、关注列表、当前用户简要信息等）")
public class UserVO {
    @Schema(description = "用户ID", example = "1")
    private Long id;

    @Schema(description = "用户昵称", example = "RateHub_user")
    private String nickName;

    @Schema(description = "用户头像URL", example = "http://localhost:9000/ratehub/avatar/default.png")
    private String icon;
}
