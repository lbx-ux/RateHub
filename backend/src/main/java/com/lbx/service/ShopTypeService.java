package com.lbx.service;

import com.lbx.model.entity.ShopType;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

public interface ShopTypeService extends IService<ShopType> {

    List<ShopType> listtype();
}
