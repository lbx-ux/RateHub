package com.lbx.controller;

import com.lbx.common.result.Result;
import com.lbx.model.vo.VoucherVO;
import com.lbx.service.VoucherService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/voucher")
@RequiredArgsConstructor
public class VoucherController {
    private final VoucherService voucherService;

    //查询商户的优惠卷列表
    @GetMapping("/list/{shopId}")
    public Result<List<VoucherVO>> list(@PathVariable Long shopId){
        return Result.success(voucherService.listByShopId(shopId));
    }
}
