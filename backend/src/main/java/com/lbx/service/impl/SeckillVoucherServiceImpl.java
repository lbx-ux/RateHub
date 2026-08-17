package com.lbx.service.impl;

import cn.hutool.core.util.IdUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lbx.common.exception.BusinessException;
import com.lbx.config.RabbitMQConfig;
import com.lbx.mapper.SeckillVoucherMapper;
import com.lbx.model.dto.UserDTO;
import com.lbx.model.entity.SeckillVoucher;
import com.lbx.model.entity.VoucherOrder;
import com.lbx.service.SeckillVoucherService;
import com.lbx.utils.UserHolder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class SeckillVoucherServiceImpl extends ServiceImpl<SeckillVoucherMapper, SeckillVoucher> implements SeckillVoucherService {

    private final StringRedisTemplate stringRedisTemplate;
    private final RabbitTemplate rabbitTemplate;

    // 加载秒杀原子判定与预扣减 Lua 脚本
    private static final DefaultRedisScript<Long> SECKILL_SCRIPT;
    static {
        SECKILL_SCRIPT = new DefaultRedisScript<>();
        SECKILL_SCRIPT.setLocation(new ClassPathResource("seckill.lua"));
        SECKILL_SCRIPT.setResultType(Long.class);
    }

    @Override
    public Long seckill(Long voucherId) {
        // 1. 获取当前登录用户
        UserDTO user = UserHolder.getUser();
        if (user == null) {
            throw new BusinessException("请先登录");
        }
        Long userId = user.getId();

        // 2. 生成雪花算法全局唯一订单 ID
        long orderId = IdUtil.getSnowflakeNextId();

        // 3. 执行 Lua 脚本，在 Redis 内存中原子判定资格并预扣库存（毫秒级极速返回）
        String stockKey = "seckill:stock:" + voucherId;
        String orderKey = "seckill:order:" + voucherId;
        Long result = stringRedisTemplate.execute(
                SECKILL_SCRIPT,
                List.of(stockKey, orderKey),
                userId.toString()
        );

        // 4. 判断 Lua 执行结果
        if (result != 0) {
            // result == 1: 库存不足; result == 2: 重复下单
            throw new BusinessException(result == 1 ? "当前库存不足" : "请勿重复下单");
        }

        // 5. 资格校验通过，封装订单对象
        VoucherOrder voucherOrder = VoucherOrder.builder()
                .id(orderId)
                .userId(userId)
                .voucherId(voucherId)
                .build();

        // 6. 发送订单消息至 RabbitMQ 队列，由 Worker 异步削峰落库
        rabbitTemplate.convertAndSend(
                RabbitMQConfig.SECKILL_EXCHANGE,
                RabbitMQConfig.SECKILL_ROUTING_KEY,
                JSONUtil.toJsonStr(voucherOrder)
        );

        log.info("秒杀资格校验成功，订单已发送至 RabbitMQ，orderId: {}, userId: {}", orderId, userId);

        // 7. 立即向前端返回订单 ID，无需等待数据库 I/O
        return orderId;
    }
}
