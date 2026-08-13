package com.lbx.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.lbx.common.exception.BusinessException;
import com.lbx.mapper.VoucherOrderMapper;
import com.lbx.model.dto.UserDTO;
import com.lbx.model.entity.SeckillVoucher;
import com.lbx.mapper.SeckillVoucherMapper;
import com.lbx.model.entity.VoucherOrder;
import com.lbx.service.SeckillVoucherService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lbx.utils.UserHolder;
import lombok.RequiredArgsConstructor;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

import static com.lbx.common.constant.RedisConstants.SECKILL_LOCK_KEY;

@Service
@RequiredArgsConstructor
public class SeckillVoucherServiceImpl extends ServiceImpl<SeckillVoucherMapper, SeckillVoucher> implements SeckillVoucherService {
    private final VoucherOrderMapper voucherOrderMapper;
    private final RedissonClient redissonClient;

    /* ==================== 手写 Set+Lua 分布式锁 ====================
     * 缺点：不可重入、锁 TTL 固定不可续期（业务超时锁过期互斥失效）、拿不到锁直接失败无重试
     * 现改用 Redisson，见下方 createVoucherOrder
    private final StringRedisTemplate stringRedisTemplate;

    // Lua 解锁脚本：比较锁的归属 + 删除锁，两步原子执行，防止误删
    private static final DefaultRedisScript<Long> UNLOCK_SCRIPT;
    static {
        UNLOCK_SCRIPT = new DefaultRedisScript<>();
        UNLOCK_SCRIPT.setLocation(new ClassPathResource("unlock.lua"));
        UNLOCK_SCRIPT.setResultType(Long.class);
    }

    // 每个 JVM 实例一个唯一前缀，防止不同实例的线程 ID 相同导致锁归属误判
    private static final String ID_PREFIX = UUID.randomUUID().toString(true) + "-";

    // 加锁：SET lockKey threadId NX EX 10，一条命令同时保证互斥与过期时间，防止死锁
    public boolean tryLock(String key){
        // 锁的值存入当前线程标识，释放锁时校验归属
        String threadId = ID_PREFIX + Thread.currentThread().getId();
        Boolean flag = stringRedisTemplate.opsForValue().setIfAbsent(key, threadId, SECKILL_LOCK_TTL, TimeUnit.SECONDS);
        return BooleanUtils.isTrue(flag);
    }

    // 解锁：通过 Lua 脚本原子地执行"判断锁归属 + 删除锁"，
    // 避免业务超时锁自动过期后，误删其他线程刚获取的锁
    public void unlock(String key){
        String threadId = ID_PREFIX + Thread.currentThread().getId();
        stringRedisTemplate.execute(UNLOCK_SCRIPT, Collections.singletonList(key), threadId);
    }
    ==================== Set+Lua 分布式锁结束 ==================== */

    @Override
    public Long seckill(Long id) {
        // 查询秒杀优惠卷
        SeckillVoucher seckillVoucher = this.getById(id);
        if(seckillVoucher == null){
            throw new BusinessException("秒杀优惠卷不存在");
        }
        // 判断秒杀时间
        LocalDateTime now = LocalDateTime.now();
        if (seckillVoucher.getBeginTime().isAfter(now)) {
            throw new BusinessException("秒杀还未开始");
        }
        if (seckillVoucher.getEndTime().isBefore(now)) {
            throw new BusinessException("秒杀已经结束");
        }
        //查询库存
        if(seckillVoucher.getStock()<1){
            throw new BusinessException("当前库存不足");
        }
        return createVoucherOrder(id);
    }

    public Long createVoucherOrder(Long voucherId){
        // 查询当前用户
        UserDTO user = UserHolder.getUser();
        Long userId = user.getId();

        // 以用户为粒度加锁，让同一用户的并发请求串行执行，一人一单校验才可靠
        String lockKey = SECKILL_LOCK_KEY + userId;
        RLock lock = redissonClient.getLock(lockKey);
        // 尝试获取锁：不指定租约时间，交给 WatchDog 看 门 狗每 10 秒自动续期，
        // 业务执行多久锁就持有多久，解决手写锁"固定 TTL 不可续期"的问题
        boolean isLock = lock.tryLock();
        if(!isLock){
            throw new BusinessException("请勿重复下单");
        }
        try {
            //一人一单
            Long count = voucherOrderMapper.selectCount(new LambdaQueryWrapper<VoucherOrder>()
                    .eq(VoucherOrder::getVoucherId,voucherId)
                    .eq(VoucherOrder::getUserId, userId));

            // 如果 count > 0，说明该用户已经下过单
            if (count > 0) {
                throw new BusinessException("当前用户已购买");
            }

            boolean update = this.lambdaUpdate().
                    eq(SeckillVoucher::getVoucherId,voucherId).
                    gt(SeckillVoucher::getStock, 0).
                    setSql("stock=stock-1").
                    update();
            if(!update){
                throw new BusinessException("当前库存不足");
            }

            VoucherOrder voucherOrder = VoucherOrder.builder()
                    .voucherId(voucherId)
                    .userId(userId)
                    .build();
            voucherOrderMapper.insert(voucherOrder);
            return voucherOrder.getId();
        } finally {
            // 无论业务成功或失败，都必须释放锁（Redisson 内部校验锁归属，仅持锁线程可释放）
            lock.unlock();
        }
    }
}
