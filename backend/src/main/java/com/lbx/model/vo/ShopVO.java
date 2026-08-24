package com.lbx.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "商户视图对象（含地理距离、优惠券标识等扩展字段）")
public class ShopVO {
    @Schema(description = "商户ID", example = "1")
    private Long id;

    @Schema(description = "商户名称", example = "星巴克咖啡 (西湖店)")
    private String name;

    @Schema(description = "商户类型ID", example = "1")
    private Long typeId;

    @Schema(description = "商户图片（多张逗号分隔）", example = "http://localhost:9000/ratehub/shop/1.jpg")
    private String images;

    @Schema(description = "所属商圈/区域", example = "西湖风景名胜区")
    private String area;

    @Schema(description = "详细地址", example = "西湖区南山路100号")
    private String address;

    @Schema(description = "经度", example = "120.149192")
    private String x;

    @Schema(description = "纬度", example = "30.316078")
    private String y;

    @Schema(description = "人均消费（分）", example = "4500")
    private Long avgPrice;

    @Schema(description = "销量/已售数量", example = "1024")
    private Integer sold;

    @Schema(description = "评价数量", example = "580")
    private Integer comments;

    @Schema(description = "评分（得分乘以10，如45代表4.5分）", example = "45")
    private Integer score;

    @Schema(description = "营业时间", example = "10:00-22:00")
    private String openHours;

    @Schema(description = "是否存在可用优惠券", example = "true")
    private Boolean hasVoucher;

    @Schema(description = "与当前定位的距离（米）", example = "350.5")
    private Double distance;
}
