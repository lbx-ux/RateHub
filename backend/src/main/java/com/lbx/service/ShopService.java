package com.lbx.service;

import com.lbx.common.result.Result;
import com.lbx.model.entity.Shop;
import com.baomidou.mybatisplus.extension.service.IService;
import com.lbx.model.qo.ShopQueryQO;

import java.util.List;

public interface ShopService extends IService<Shop> {

    Shop queryShopById(Long id);

    List<Shop> queryShopByName(String name, Integer current);

    Result<?> queryShopByType(ShopQueryQO queryQO);
}
