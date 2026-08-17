-- 1. 参数列表
-- KEYS[1]: 优惠券库存 Key (seckill:stock:voucherId)
-- KEYS[2]: 一人一单用户集合 Key (seckill:order:voucherId)
-- ARGV[1]: 当前下单用户 ID (userId)
local stockKey = KEYS[1]
local orderKey = KEYS[2]
local userId = ARGV[1]

-- 2. 校验库存是否充足
local stock = redis.call('get', stockKey)
if (not stock or tonumber(stock) <= 0) then
    -- 库存不足，返回 1
    return 1
end

-- 3. 校验一人一单（判断 userId 是否在 Set 中）
if (redis.call('sismember', orderKey, userId) == 1) then
    -- 用户已购买过，返回 2
    return 2
end

-- 4. 扣减库存 & 记录下单用户
redis.call('incrby', stockKey, -1)
redis.call('sadd', orderKey, userId)

-- 5. 资格校验与预扣减成功，返回 0
return 0
