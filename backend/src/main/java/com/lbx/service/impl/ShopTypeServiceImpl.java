package com.lbx.service.impl;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.lbx.model.entity.ShopType;
import com.lbx.mapper.ShopTypeMapper;
import com.lbx.service.ShopTypeService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

import static com.lbx.common.constant.RedisConstants.CACHE_SHOP_TYPE_KEY;

@Service
@RequiredArgsConstructor
public class ShopTypeServiceImpl extends ServiceImpl<ShopTypeMapper, ShopType> implements ShopTypeService {
    private final StringRedisTemplate stringRedisTemplate;

    @Override
    public List<ShopType> listtype() {
        String shopTypeJSon = stringRedisTemplate.opsForValue().get(CACHE_SHOP_TYPE_KEY);
        if(StrUtil.isNotEmpty(shopTypeJSon)){
            return JSONUtil.toList(shopTypeJSon, ShopType.class);
        }
        List<ShopType> list = this.list();
        stringRedisTemplate.opsForValue().set(CACHE_SHOP_TYPE_KEY,JSONUtil.toJsonStr(list));
        return list;
    }
}
