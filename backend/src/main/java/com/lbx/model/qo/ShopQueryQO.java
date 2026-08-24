package com.lbx.model.qo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "商户列表查询参数（支持类型与地理位置搜索）")
public class ShopQueryQO {
    @Schema(description = "商户类型ID", example = "1")
    private Integer typeId;

    @Schema(description = "页码（默认第1页）", example = "1")
    private Integer current = 1;

    @Schema(description = "排序字段（如 comments、score、sold）", example = "comments")
    private String sortBy;

    @Schema(description = "搜索范围最大距离（米）", example = "5000")
    private Integer distance;

    // 写死默认坐标（杭州市拱墅区），方便前端未传坐标时测试 GEO 功能
    @Schema(description = "经度（默认杭州市拱墅区经度）", example = "120.149192")
    private Double x = 120.149192;

    @Schema(description = "纬度（默认杭州市拱墅区纬度）", example = "30.316078")
    private Double y = 30.316078;
}
