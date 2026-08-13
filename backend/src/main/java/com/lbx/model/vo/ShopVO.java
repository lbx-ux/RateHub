package com.lbx.model.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ShopVO {
    private Long id;

    private String name;

    private Long typeId;

    private String images;

    private String area;

    private String address;

    private String x;

    private String y;

    private Long avgPrice;

    private Integer sold;

    private Integer comments;

    private Integer score;

    private String openHours;

    private Boolean hasVoucher;

    private Double distance;
}
