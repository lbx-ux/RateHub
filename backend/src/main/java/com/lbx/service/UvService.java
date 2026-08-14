package com.lbx.service;

import com.lbx.model.vo.UvStatsVO;

public interface UvService {

    /**
     * 查询平台 UV 统计数据
     * 通过合并 Redis HyperLogLog 中多日的 daily key，得到近 7 天和近 30 天的去重 UV
     *
     * @return 包含今日、近7天、近30天 UV 的统计结果
     */
    UvStatsVO getUvStats();
}
