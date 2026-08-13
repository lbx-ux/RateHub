package com.lbx.model.qo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BlogQO {
    private Long shopId;

    private String title;

    private String images;

    private String content;
}
