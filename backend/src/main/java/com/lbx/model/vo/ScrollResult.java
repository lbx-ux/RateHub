package com.lbx.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "滚动分页查询结果（适用于关注流 Feed 等游标分页场景）")
public class ScrollResult {
    @Schema(description = "数据列表")
    private List<BlogVO> list;

    @Schema(description = "本页最小时间戳（作为下一次查询的 lastId）", example = "1724500000000")
    private Long minTime;

    @Schema(description = "偏移量（与 minTime 相同的数量，作为下一次查询的 offset）", example = "1")
    private Integer offset;
}
