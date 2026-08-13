package com.lbx.model.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BlogVO {
    private Long id;

    private Long shopId;

    private Long userId;

    private String name;

    private String title;

    private String images;

    private String content;

    private Integer liked;

    private Integer comments;

    private Boolean isLike;

    private LocalDateTime createTime;
}
