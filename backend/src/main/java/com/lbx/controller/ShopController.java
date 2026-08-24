package com.lbx.controller;

import com.lbx.common.result.Result;
import com.lbx.model.entity.Shop;
import com.lbx.model.qo.ShopQueryQO;
import com.lbx.model.vo.ShopVO;
import com.lbx.service.ShopService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "商户管理", description = "商户详情查询、无缓存对比、名称模糊搜索、按类型与地理位置搜索商户")
@RestController
@RequestMapping("/shop")
@RequiredArgsConstructor
public class ShopController {
    private final ShopService shopService;

    @Operation(summary = "查询商户详情（含缓存优化）", description = "根据商户ID查询商户详情，优先从 Redis 缓存获取并防击穿/穿透")
    @GetMapping("/{id}")
    public Result<Shop> queryShopById(@Parameter(description = "商户ID", example = "1", required = true) @PathVariable Long id) {
        return Result.success(shopService.queryShopById(id));
    }

    @Operation(summary = "直接查询数据库商户（无缓存对比）", description = "绕过 Redis 直接查询数据库，用于性能基准对比")
    @GetMapping("/no-cache/{id}")
    public Result<Shop> queryShopNoCache(@Parameter(description = "商户ID", example = "1", required = true) @PathVariable Long id) {
        return Result.success(shopService.getById(id));
    }

    @Operation(summary = "按名称模糊搜索商户", description = "根据商户名称关键字进行分页模糊匹配查询")
    @GetMapping("/of/name")
    public Result<List<Shop>> queryShopByName(
            @Parameter(description = "商户名称关键字", example = "星巴克", required = true) @RequestParam String name,
            @Parameter(description = "页码", example = "1") @RequestParam(defaultValue = "1") Integer current) {
        List<Shop> shops = shopService.queryShopByName(name, current);
        return Result.success(shops);
    }

    @Operation(summary = "按类型与地理位置分页查询商户", description = "支持按类型分类、经纬度距离（Redis GEO）、评价/评分/销量排序查询商户列表")
    @GetMapping("/of/type")
    public Result<List<ShopVO>> queryShopByType(ShopQueryQO queryQO) {
        return Result.success(shopService.queryShopByType(queryQO));
    }
}
