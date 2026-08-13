package com.lbx.controller;

import com.lbx.common.result.Result;
import com.lbx.model.vo.VoucherOrderVO;
import com.lbx.service.SeckillVoucherService;
import com.lbx.service.VoucherOrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/voucher-order")
@RequiredArgsConstructor
public class VoucherOrderController {
    private final VoucherOrderService voucherOrderService;
    private final SeckillVoucherService seckillVoucherService;

    //购买普通优惠卷
    @PostMapping("/normal/{id}")
    public Result<Long> normal(@PathVariable Long id){
        return Result.success(voucherOrderService.normal(id));
    }

    //购买秒杀优惠卷
    @PostMapping("/seckill/{id}")
    public Result<Long> seckill(@PathVariable Long id){
        return Result.success(seckillVoucherService.seckill(id));
    }

    //用户购买过的所有优惠卷
    @GetMapping("/my")
    public Result<List<VoucherOrderVO>> my(){
        return Result.success(voucherOrderService.my());
    }
}
