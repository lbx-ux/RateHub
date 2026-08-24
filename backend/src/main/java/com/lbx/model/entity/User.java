package com.lbx.model.entity;

import com.baomidou.mybatisplus.annotation.*;

import java.time.LocalDateTime;
import java.io.Serializable;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import lombok.experimental.Accessors;

@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("tb_user")
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "用户基础实体")
public class User implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    @Schema(description = "用户ID", example = "1")
    private Long id;

    @Schema(description = "手机号码", example = "13800138000")
    private String phone;

    @Schema(description = "登录密码（MD5/加密加盐存储）", example = "e10adc3949ba59abbe56e057f20f883e")
    private String password;

    @Schema(description = "用户昵称", example = "RateHub_user")
    private String nickName;

    @Schema(description = "用户头像URL", example = "http://localhost:9000/ratehub/avatar/default.png")
    private String icon;

    @TableField(fill = FieldFill.INSERT)
    @Schema(description = "创建时间", example = "2026-08-24T12:00:00")
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    @Schema(description = "更新时间", example = "2026-08-24T12:00:00")
    private LocalDateTime updateTime;


}
