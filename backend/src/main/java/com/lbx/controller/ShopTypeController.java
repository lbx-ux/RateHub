package com.lbx.controller;

import com.lbx.common.result.Result;
import com.lbx.model.entity.ShopType;
import com.lbx.service.ShopTypeService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/shop-type")
@RequiredArgsConstructor
public class ShopTypeController {
    private final ShopTypeService shopTypeService;

    @GetMapping("/list")
    public Result<List<ShopType>> list(){
        return Result.success(shopTypeService.listtype());
    }

}
