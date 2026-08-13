package com.lbx.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import java.time.LocalDateTime;
import java.io.Serializable;
import lombok.Builder;
import lombok.Data;

@Data
@TableName("tb_voucher_order")
@Builder
public class VoucherOrder implements Serializable {

    @TableId(type=IdType.ASSIGN_ID)
    private Long id;

    @TableField("user_id")
    private Long userId;

    @TableField("voucher_id")
    private Long voucherId;

    @TableField("pay_type")
    private Integer payType;

    @TableField("status")
    private Integer status;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField("pay_time")
    private LocalDateTime payTime;

    @TableField("use_time")
    private LocalDateTime useTime;

    @TableField("refund_time")
    private LocalDateTime refundTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;


}
