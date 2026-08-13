-- 释放锁：先判断锁中的标识是否与当前线程一致，一致才删除
-- 用 Lua 脚本执行是为了保证"判断 + 删除"两步操作的原子性，
-- 防止锁因业务超时而过期后，误删其他线程新获取的锁
if (redis.call('get', KEYS[1]) == ARGV[1]) then
    return redis.call('del', KEYS[1])
end
return 0
