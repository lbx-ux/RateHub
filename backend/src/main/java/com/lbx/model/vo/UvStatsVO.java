package com.lbx.model.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * UV 统计视图对象，对应接口 GET /uv/stats 的响应数据
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UvStatsVO {

    /** 今日独立访客数 */
    private Long daily;

    /** 近 7 天累计独立访客数（多日 HLL 合并去重后的基数） */
    private Long weekly;

    /** 近 30 天累计独立访客数（多日 HLL 合并去重后的基数） */
    private Long monthly;
}
