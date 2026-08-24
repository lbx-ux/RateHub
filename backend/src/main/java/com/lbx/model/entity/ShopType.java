package com.lbx.model.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.TableId;
import java.io.Serializable;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("tb_shop_type")
@Schema(description = "商户类型分类实体")
public class ShopType implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    @Schema(description = "类型ID", example = "1")
    private Long id;

    @Schema(description = "类型名称", example = "美食")
    private String name;

    @Schema(description = "类型图标URL", example = "/icons/food.png")
    private String icon;

    @Schema(description = "排序序号", example = "1")
    private Integer sort;

    @Schema(description = "创建时间", example = "2026-08-24T12:00:00")
    private LocalDateTime createTime;

    @Schema(description = "更新时间", example = "2026-08-24T12:00:00")
    private LocalDateTime updateTime;


}
