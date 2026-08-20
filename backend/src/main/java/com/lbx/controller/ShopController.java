package com.lbx.controller;

import com.lbx.common.result.Result;
import com.lbx.model.entity.Shop;
import com.lbx.model.qo.ShopQueryQO;
import com.lbx.service.ShopService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import com.lbx.model.vo.ShopVO;
import java.util.List;

@RestController
@RequestMapping("/shop")
@RequiredArgsConstructor
public class ShopController {
    private final ShopService shopService;

    //根据Id查询商户具体信息
    @GetMapping("/{id}")
    public Result<Shop> queryShopById(@PathVariable Long id){
        return Result.success(shopService.queryShopById(id));
    }

    @GetMapping("/no-cache/{id}")
    public Result<Shop> queryShopNoCache(@PathVariable Long id) {
        return Result.success(shopService.getById(id));
    }


    //按名称模糊搜索商户
    @GetMapping("/of/name")
    public Result<List<Shop>> queryShopByName(
            @RequestParam String name,
            @RequestParam(defaultValue = "1") Integer current){
        List<Shop> shops=shopService.queryShopByName(name,current);
        return Result.success(shops);
    }

    // 分页查询商铺信息
    @GetMapping("/of/type")
    public Result<List<ShopVO>> queryShopByType(ShopQueryQO queryQO) {
        return Result.success(shopService.queryShopByType(queryQO));
    }
}
