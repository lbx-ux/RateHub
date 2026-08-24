package com.lbx.controller;

import com.lbx.common.result.Result;
import com.lbx.model.vo.UvStatsVO;
import com.lbx.service.UvService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "UV 统计管理", description = "基于 Redis HyperLogLog 的日/周/月活跃独立访客统计接口")
@RestController
@RequestMapping("/uv")
@RequiredArgsConstructor
public class UvController {

    private final UvService uvService;

    @Operation(summary = "查询平台 UV 统计数据", description = "获取今日(Daily)、近7天(Weekly)、近30天(Monthly)去重后的独立访客数（公开接口，无需登录）")
    @GetMapping("/stats")
    public Result<UvStatsVO> stats() {
        return Result.success(uvService.getUvStats());
    }
}
