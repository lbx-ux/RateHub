package com.lbx.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "优惠券订单视图对象")
public class VoucherOrderVO {
    @Schema(description = "订单ID", example = "10023456789")
    private Long id;

    @Schema(description = "商户ID", example = "1")
    private Long shopId;

    @Schema(description = "优惠券ID", example = "1")
    private Long voucherId;

    @Schema(description = "优惠券标题", example = "50元代金券")
    private String title;

    @Schema(description = "支付金额（分）", example = "4500")
    private Long payValue;

    @Schema(description = "抵扣金额（分）", example = "5000")
    private Long actualValue;

    @Schema(description = "优惠券类型（0: 普通券, 1: 秒杀券）", example = "1")
    private Integer type;

    @Schema(description = "订单状态（1: 未支付, 2: 已支付, 3: 已核销, 4: 已取消, 5: 退款中, 6: 已退款）", example = "2")
    private Integer status;

    @Schema(description = "下单时间", example = "2026-08-24T12:00:00")
    private LocalDateTime createTime;
}
