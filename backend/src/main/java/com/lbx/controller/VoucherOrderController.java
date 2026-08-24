package com.lbx.controller;

import com.lbx.common.result.Result;
import com.lbx.model.vo.VoucherOrderVO;
import com.lbx.service.SeckillVoucherService;
import com.lbx.service.VoucherOrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "优惠券订单管理", description = "普通优惠券购买、秒杀优惠券下单、我的订单列表相关接口")
@RestController
@RequestMapping("/voucher-order")
@RequiredArgsConstructor
public class VoucherOrderController {
    private final VoucherOrderService voucherOrderService;
    private final SeckillVoucherService seckillVoucherService;

    @Operation(summary = "购买普通优惠券", description = "购买指定普通代金券并生成订单")
    @PostMapping("/normal/{id}")
    public Result<Long> normal(@Parameter(description = "优惠券ID", example = "1", required = true) @PathVariable Long id) {
        return Result.success(voucherOrderService.normal(id));
    }

    @Operation(summary = "秒杀下单优惠券", description = "基于 Redis Lua 脚本预减库存与一人一单校验，RabbitMQ 异步创建订单")
    @PostMapping("/seckill/{id}")
    public Result<Long> seckill(@Parameter(description = "秒杀优惠券ID", example = "1", required = true) @PathVariable Long id) {
        return Result.success(seckillVoucherService.seckill(id));
    }

    @Operation(summary = "查询我的优惠券订单列表", description = "获取当前登录用户购买的所有优惠券订单")
    @GetMapping("/my")
    public Result<List<VoucherOrderVO>> my() {
        return Result.success(voucherOrderService.my());
    }
}
