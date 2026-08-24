package com.lbx.controller;

import com.lbx.common.result.Result;
import com.lbx.model.entity.ShopType;
import com.lbx.service.ShopTypeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "商户类型管理", description = "商户分类列表查询相关接口")
@RestController
@RequestMapping("/shop-type")
@RequiredArgsConstructor
public class ShopTypeController {
    private final ShopTypeService shopTypeService;

    @Operation(summary = "查询商户分类列表", description = "查询所有商户类型分类列表（优先从 Redis 缓存获取）")
    @GetMapping("/list")
    public Result<List<ShopType>> list() {
        return Result.success(shopTypeService.listtype());
    }

}
