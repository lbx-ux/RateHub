package com.lbx.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "探店日记详情/列表视图对象")
public class BlogVO {
    @Schema(description = "日记ID", example = "1")
    private Long id;

    @Schema(description = "商户ID", example = "1")
    private Long shopId;

    @Schema(description = "发布者用户ID", example = "1")
    private Long userId;

    @Schema(description = "发布者昵称", example = "RateHub_user")
    private String name;

    @Schema(description = "发布者头像URL", example = "http://localhost:9000/ratehub/avatar/default.png")
    private String icon;

    @Schema(description = "日记标题", example = "打卡西湖边这家绝美咖啡馆！")
    private String title;

    @Schema(description = "日记图片列表（逗号分隔的图片URL）", example = "http://localhost:9000/ratehub/blog/1.jpg,http://localhost:9000/ratehub/blog/2.jpg")
    private String images;

    @Schema(description = "日记正文内容", example = "环境非常棒，服务态度好，推荐招牌冰美式和巴斯克蛋糕。")
    private String content;

    @Schema(description = "点赞数量", example = "128")
    private Integer liked;

    @Schema(description = "评论数量", example = "36")
    private Integer comments;

    @Schema(description = "当前登录用户是否已点赞（true: 已点赞, false: 未点赞）", example = "false")
    private Boolean isLike;

    @Schema(description = "发布时间", example = "2026-08-24T12:00:00")
    private LocalDateTime createTime;
}
