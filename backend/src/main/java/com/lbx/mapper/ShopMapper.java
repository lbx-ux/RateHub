package com.lbx.mapper;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lbx.model.entity.Shop;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lbx.model.vo.ShopVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface ShopMapper extends BaseMapper<Shop> {

    List<ShopVO> queryShopVOByIds(@Param("ids") List<Long> ids);

    List<ShopVO> queryShopVOByIdsWithSort(Page<ShopVO> page,
                                          @Param("ids") List<Long> ids,
                                          @Param("sortBy") String sortBy);
}
