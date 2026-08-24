package com.lbx.controller;

import com.lbx.common.result.Result;
import com.lbx.model.vo.VoucherVO;
import com.lbx.service.VoucherService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "优惠券管理", description = "优惠券查询相关接口")
@RestController
@RequestMapping("/voucher")
@RequiredArgsConstructor
public class VoucherController {
    private final VoucherService voucherService;

    @Operation(summary = "查询商户的优惠券列表", description = "根据商户ID查询该商户下的所有普通优惠券与秒杀优惠券")
    @GetMapping("/list/{shopId}")
    public Result<List<VoucherVO>> list(@Parameter(description = "商户ID", example = "1", required = true) @PathVariable Long shopId) {
        return Result.success(voucherService.listByShopId(shopId));
    }
}
