package com.lbx.model.qo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "发布探店日记请求参数")
public class BlogQO {
    @Schema(description = "关联商户ID", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long shopId;

    @Schema(description = "日记标题", example = "打卡西湖边这家绝美咖啡馆！", requiredMode = Schema.RequiredMode.REQUIRED)
    private String title;

    @Schema(description = "日记图片列表（逗号分隔的图片URL）", example = "http://localhost:9000/ratehub/blog/1.jpg,http://localhost:9000/ratehub/blog/2.jpg")
    private String images;

    @Schema(description = "日记正文内容", example = "环境非常棒，服务态度好，推荐招牌冰美式和巴斯克蛋糕。")
    private String content;
}
