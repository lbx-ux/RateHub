package com.lbx.common.constant;

public class RedisConstants {
    public static final String LOGIN_TOKEN_KEY = "login:token:";
    public static final Long LOGIN_TOKEN_TTL=60L;

    public static final String LOGIN_USER_KEY = "login:user:";
    public static final Long LOGIN_USER_TTL=60L;

    public static final String CACHE_SHOP_TYPE_KEY="cache:shop:type";

    public static final String CACHE_SHOP_KEY="cache:shop:";
    public static final Long  CACHE_SHOP_TTL=60L;

    public static final String LOCK_SHOP_KEY="lock:shop:";
    public static final Long LOCK_SHOP_TTL=10L;

    public static final String SECKILL_LOCK_KEY="lock:order:";
    public static final Long SECKILL_LOCK_TTL=10L;

    public static final String BLOG_LIKE_KEY="blog:liked:";

    // UV 统计：仅写每日 key，查询时动态合并多天 key 得到周/月数据
    // 完整 key 示例: uv:daily:20260814
    public static final String UV_DAILY_KEY = "uv:daily:";
}
