package com.lbx.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "用户信息传输对象")
public class UserDTO {
    @Schema(description = "用户ID", example = "1")
    private Long id;

    @Schema(description = "用户昵称", example = "RateHub_user")
    private String nickName;

    @Schema(description = "用户头像URL", example = "http://localhost:9000/ratehub/avatar/default.png")
    private String icon;
}
