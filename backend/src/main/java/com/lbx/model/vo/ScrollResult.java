package com.lbx.model.vo;

import com.lbx.model.entity.Blog;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ScrollResult {
    private List<Blog> list;
    private Long minTime;
    private Integer offset;
}
