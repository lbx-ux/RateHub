package com.lbx.service.impl;

import com.lbx.common.constant.RedisConstants;
import com.lbx.model.vo.UvStatsVO;
import com.lbx.service.UvService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UvServiceImpl implements UvService {

    private final StringRedisTemplate stringRedisTemplate;

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd");

    @Override
    public UvStatsVO getUvStats() {
        LocalDate today = LocalDate.now();

        // ---- 今日 UV：直接 PFCOUNT 单个 key ----
        String todayKey = RedisConstants.UV_DAILY_KEY + today.format(FORMATTER);
        Long daily = stringRedisTemplate.opsForHyperLogLog().size(todayKey);

        // ---- 近 7 天 UV：PFCOUNT 传入 7 个 daily key，Redis 内部合并去重 ----
        String[] weeklyKeys = buildKeys(today, 7);
        Long weekly = stringRedisTemplate.opsForHyperLogLog().size(weeklyKeys);

        // ---- 近 30 天 UV：PFCOUNT 传入 30 个 daily key，Redis 内部合并去重 ----
        String[] monthlyKeys = buildKeys(today, 30);
        Long monthly = stringRedisTemplate.opsForHyperLogLog().size(monthlyKeys);

        return new UvStatsVO(
                daily   == null ? 0L : daily,
                weekly  == null ? 0L : weekly,
                monthly == null ? 0L : monthly
        );
    }

    /**
     * 生成从今天往前 n 天（含今天）的 daily key 数组
     * 示例（n=3，今天=20260814）: ["uv:daily:20260812", "uv:daily:20260813", "uv:daily:20260814"]
     *
     * @param endDate 结束日期（通常为今天）
     * @param days    天数
     * @return key 数组，可直接传入 HyperLogLog.size()
     */
    private String[] buildKeys(LocalDate endDate, int days) {
        List<String> keys = new ArrayList<>(days);
        for (int i = days - 1; i >= 0; i--) {
            keys.add(RedisConstants.UV_DAILY_KEY + endDate.minusDays(i).format(FORMATTER));
        }
        return keys.toArray(new String[0]);
    }
}
