package com.lbx.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * UV 统计视图对象，对应接口 GET /uv/stats 的响应数据
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "UV 统计响应视图对象")
public class UvStatsVO {

    @Schema(description = "今日独立访客数 (Daily UV)", example = "1250")
    private Long daily;

    @Schema(description = "近 7 天累计独立访客数（多日 HLL 合并去重后的基数）", example = "6820")
    private Long weekly;

    @Schema(description = "近 30 天累计独立访客数（多日 HLL 合并去重后的基数）", example = "24500")
    private Long monthly;
}
