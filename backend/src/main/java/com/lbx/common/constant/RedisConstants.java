package com.lbx.common.constant;

public class RedisConstants {
    public static final String LOGIN_TOKEN_KEY = "login:token:";
    public static final Long LOGIN_TOKEN_TTL=60L;

    public static final String LOGIN_USER_KEY = "login:user:";
    public static final Long LOGIN_USER_TTL=60L;

    public static final String CACHE_SHOP_TYPE_KEY="cache:shop:type";

    public static final String CACHE_SHOP_KEY="cache:shop";
    public static final Long  CACHE_SHOP_TTL=60L;

    public static final String LOCK_SHOP_KEY="lock:shop:";
    public static final Long LOCK_SHOP_TTL=10L;

    public static final String SECKILL_LOCK_KEY="lock:order:";
    public static final Long SECKILL_LOCK_TTL=10L;

    public static final String BLOG_LIKE_KEY="blog:liked:";
}
