package com.lbx.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "个人中心日记简略视图对象")
public class BlogOfMe {
    @Schema(description = "日记ID", example = "1")
    private Long id;

    @Schema(description = "日记标题", example = "打卡西湖边这家绝美咖啡馆！")
    private String title;

    @Schema(description = "日记图片列表（逗号分隔）", example = "http://localhost:9000/ratehub/blog/1.jpg")
    private String images;

    @Schema(description = "点赞数量", example = "12")
    private Integer liked;
}
