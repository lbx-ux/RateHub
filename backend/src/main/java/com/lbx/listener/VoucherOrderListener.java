package com.lbx.listener;

import cn.hutool.json.JSONUtil;
import com.lbx.config.RabbitMQConfig;
import com.lbx.mapper.VoucherOrderMapper;
import com.lbx.model.entity.SeckillVoucher;
import com.lbx.model.entity.VoucherOrder;
import com.lbx.service.SeckillVoucherService;
import com.rabbitmq.client.Channel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

import java.io.IOException;

import static com.lbx.common.constant.RedisConstants.SECKILL_LOCK_KEY;

@Component
@Slf4j
@RequiredArgsConstructor
public class VoucherOrderListener {

    private final VoucherOrderMapper voucherOrderMapper;
    private final SeckillVoucherService seckillVoucherService;
    private final RedissonClient redissonClient;
    private final TransactionTemplate transactionTemplate;

    @RabbitListener(queues = RabbitMQConfig.SECKILL_QUEUE)
    public void listenVoucherOrder(String msg, Channel channel, Message message) throws IOException {
        VoucherOrder voucherOrder = JSONUtil.toBean(msg, VoucherOrder.class);
        log.info("监听到秒杀订单异步落库消息: {}", voucherOrder);

        Long userId = voucherOrder.getUserId();
        // 兜底分布式锁，防止极端情况下重复消费
        String lockKey = SECKILL_LOCK_KEY + userId;
        RLock lock = redissonClient.getLock(lockKey);
        boolean isLock = lock.tryLock();
        if (!isLock) {
            log.warn("获取分布式锁失败，可能是重复并发消息: {}", voucherOrder.getId());
            // 手动确认丢弃重复消息
            channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
            return;
        }

        try {
            // 编程式事务包裹：扣减 MySQL 库存与插入订单
            transactionTemplate.executeWithoutResult(status -> {
                // 1. 扣减数据库库存（乐观锁防超卖）
                boolean update = seckillVoucherService.lambdaUpdate()
                        .eq(SeckillVoucher::getVoucherId, voucherOrder.getVoucherId())
                        .gt(SeckillVoucher::getStock, 0)
                        .setSql("stock = stock - 1")
                        .update();

                if (!update) {
                    log.error("数据库库存扣减失败，库存可能已售罄: {}", voucherOrder);
                    return;
                }

                // 2. 插入订单
                voucherOrderMapper.insert(voucherOrder);
            });

            // 3. 业务成功，手动 ACK 确认
            channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
            log.info("秒杀订单落库成功: {}", voucherOrder.getId());
        } catch (Exception e) {
            log.error("秒杀订单落库异常: {}", voucherOrder.getId(), e);
            // 发生异常时 NACK，丢回队列重试
            channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, true);
        } finally {
            lock.unlock();
        }
    }
}
