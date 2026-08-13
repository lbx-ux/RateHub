package com.lbx.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lbx.common.constant.SystemConstants;
import com.lbx.common.exception.BusinessException;
import com.lbx.common.result.Result;
import com.lbx.model.entity.Shop;
import com.lbx.mapper.ShopMapper;
import com.lbx.model.qo.ShopQueryQO;
import com.lbx.model.vo.ShopVO;
import com.lbx.service.ShopService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lbx.utils.CacheClient;
import lombok.RequiredArgsConstructor;
import org.springframework.data.geo.Distance;
import org.springframework.data.geo.GeoResult;
import org.springframework.data.geo.GeoResults;
import org.springframework.data.redis.connection.RedisGeoCommands;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.domain.geo.GeoReference;
import org.springframework.data.redis.domain.geo.GeoShape;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.TimeUnit;

import static com.lbx.common.constant.RedisConstants.*;
import static com.lbx.common.constant.SystemConstants.DEFAULT_PAGE_SIZE;

@Service
@RequiredArgsConstructor
public class ShopServiceImpl extends ServiceImpl<ShopMapper, Shop> implements ShopService {
    private final StringRedisTemplate stringRedisTemplate;
    private final CacheClient cacheClient;

    @Override
    public Shop queryShopById(Long id) {
        Shop shop = cacheClient.queryWithMutex(
                CACHE_SHOP_KEY,
                LOCK_SHOP_KEY,
                id,
                Shop.class,
                this::getById,
                CACHE_SHOP_TTL,
                TimeUnit.MINUTES
        );
        if(shop == null){
            throw new BusinessException("店铺不存在");
        }
        return shop;
    }

    @Override
    public List<Shop> queryShopByName(String name, Integer current) {
        Page<Shop> pageParam = new Page<>(current, DEFAULT_PAGE_SIZE);
        Page<Shop> page = this.page(pageParam,
                Wrappers.<Shop>lambdaQuery().like(Shop::getName,name));
        return page.getRecords();
    }

    //TODO 分页查询
    @Override
    public Result<?> queryShopByType(ShopQueryQO queryQO) {
        Double x = queryQO.getX();
        Double y = queryQO.getY();

        String sortBy = queryQO.getSortBy();
        // 判断是否为默认排序（即按距离排序），sortBy 为空说明没有指定按评分/销量排序
        boolean isDefaultSort = StrUtil.isBlank(sortBy);

        // 计算分页的起止偏移量：from 为跳过条数，end 为需要查询到的总条数
        int from = (queryQO.getCurrent() - 1) * SystemConstants.DEFAULT_PAGE_SIZE;
        int end = from + SystemConstants.DEFAULT_PAGE_SIZE;
        // Redis GEO 的 key 按店铺类型区分，格式为 shop:geo:{typeId}
        String key = "shop:geo:" + queryQO.getTypeId();

        // 前端未传距离时，默认搜索 5000 米（5km）范围内的商铺
        int odistance = queryQO.getDistance() != null ?queryQO.getDistance() : 5000;
        // 构造圆形搜索区域：以 (x, y) 为圆心，odistance 为半径
        GeoShape shape = GeoShape.byRadius(new Distance(odistance, RedisGeoCommands.DistanceUnit.METERS));
        // 构造搜索的圆心坐标参考点
        GeoReference<String> reference = GeoReference.fromCoordinate(x, y);

        RedisGeoCommands.GeoSearchCommandArgs args = RedisGeoCommands.GeoSearchCommandArgs.newGeoSearchArgs()
                .includeDistance(); // 返回结果中附带距离值，后续用于展示"距您 xxx 米"

        if (isDefaultSort) {
            // 【按距离排序】：让 Redis 按距离升序排列，并只返回前 end 条（覆盖当前页所需数据即可）
            args.sortAscending().limit(end);
        } else {
            // 【按评分/人气排序】：Redis 无法按评分排序，因此先取出半径内所有商铺 ID（上限 5000），
            // 后续再交给数据库按评分/销量排序并分页
            args.limit(5000);
        }

        // 执行 Redis GEO 搜索，返回半径内的商铺 ID 列表及各自距离
        GeoResults<RedisGeoCommands.GeoLocation<String>> searchResults = stringRedisTemplate.opsForGeo()
                .search(key, reference, shape, args);
        if(searchResults == null){
            return Result.success(Collections.emptyList());
        }

        List<GeoResult<RedisGeoCommands.GeoLocation<String>>> content = searchResults.getContent();
        if (content.isEmpty()) {
            return Result.success(Collections.emptyList());
        }

        List<Long> ids = new ArrayList<>(content.size());
        // 缓存每个商铺 ID 到其距离的映射，后续用于给 ShopVO 填充距离字段
        Map<String, Distance> distanceMap = new HashMap<>(content.size());

        if (isDefaultSort) {
            // 【按距离排序的分页逻辑】：
            // Redis 已按距离升序返回了前 end 条数据，只需跳过前 from 条即可实现分页
            if (content.size() <= from) {
                return Result.success(Collections.emptyList());
            }
            content.stream().skip(from).forEach(result -> {
                String shopIdStr = result.getContent().getName();
                ids.add(Long.valueOf(shopIdStr));
                distanceMap.put(shopIdStr, result.getDistance());
            });
        } else {
            // 【按评分/人气排序】：不需要分页跳过，先收集所有 ID，排序和分页交给数据库处理
            content.forEach(result -> {
                String shopIdStr = result.getContent().getName();
                ids.add(Long.valueOf(shopIdStr));
                distanceMap.put(shopIdStr, result.getDistance());
            });
        }

        if (ids.isEmpty()) {
            return Result.success(Collections.emptyList());
        }

        List<ShopVO> shops;
        if (isDefaultSort) {
            shops = baseMapper.queryShopVOByIds(ids);
        } else {
            Page<ShopVO> page = new Page<>(queryQO.getCurrent(), DEFAULT_PAGE_SIZE);
            shops = baseMapper.queryShopVOByIdsWithSort(page, ids, sortBy);
        }

        // 统一为所有商铺补充距离信息
        shops.forEach(shop -> {
            Distance distance = distanceMap.get(shop.getId().toString());
            if (distance != null) {
                shop.setDistance(distance.getValue());
            }
        });

        return Result.success(shops);
    }
}
