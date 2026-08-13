package com.lbx.model.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BlogCommentVO {
    private Long id;

    private Long userId;

    private Long blogId;

    private Long parentId;

    private String content;


    private LocalDateTime createTime;
}
