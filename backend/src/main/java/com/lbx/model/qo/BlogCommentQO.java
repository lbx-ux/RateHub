package com.lbx.model.qo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "发表日记评论请求参数")
public class BlogCommentQO {

    @Schema(description = "日记ID", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long blogId;

    @Schema(description = "评论内容", example = "看起来很不错，下次也去试试！", requiredMode = Schema.RequiredMode.REQUIRED)
    private String content;
}
