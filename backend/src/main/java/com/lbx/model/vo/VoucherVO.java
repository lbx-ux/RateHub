package com.lbx.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "优惠券详情视图对象")
public class VoucherVO {
    @Schema(description = "优惠券ID", example = "1")
    private Long id;

    @Schema(description = "商铺ID", example = "1")
    private Long shopId;

    @Schema(description = "代金券标题", example = "50元代金券")
    private String title;

    @Schema(description = "副标题", example = "全场通用，除烟酒饮料")
    private String subTitle;

    @Schema(description = "使用规则", example = "周一至周日可用，单次最多叠加2张")
    private String rules;

    @Schema(description = "支付金额（分）", example = "4500")
    private Long payValue;

    @Schema(description = "抵扣金额（分）", example = "5000")
    private Long actualValue;

    @Schema(description = "优惠券类型（0: 普通券, 1: 秒杀券）", example = "1")
    private Integer type;

    @Schema(description = "库存", example = "100")
    private Integer stock;

    @Schema(description = "生效时间（秒杀券适用）", example = "2026-08-24T10:00:00")
    private LocalDateTime beginTime;

    @Schema(description = "失效时间（秒杀券适用）", example = "2026-08-24T12:00:00")
    private LocalDateTime endTime;
}
