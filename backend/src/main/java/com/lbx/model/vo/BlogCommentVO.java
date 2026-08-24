package com.lbx.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "日记评论视图对象")
public class BlogCommentVO {
    @Schema(description = "评论ID", example = "1")
    private Long id;

    @Schema(description = "评论者用户ID", example = "1")
    private Long userId;

    @Schema(description = "所属日记ID", example = "1")
    private Long blogId;

    @Schema(description = "父评论ID（0 表示顶级评论）", example = "0")
    private Long parentId;

    @Schema(description = "评论内容", example = "这家店真的很好吃！")
    private String content;

    @Schema(description = "评论时间", example = "2026-08-24T12:00:00")
    private LocalDateTime createTime;
}
