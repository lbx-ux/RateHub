package com.lbx.controller;

import com.lbx.common.result.Result;
import com.lbx.model.vo.UvStatsVO;
import com.lbx.service.UvService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/uv")
@RequiredArgsConstructor
public class UvController {

    private final UvService uvService;

    /**
     * 查询平台全局 UV 统计
     * GET /uv/stats
     * 无需登录（在 MvcConfig 中已排除登录拦截）
     */
    @GetMapping("/stats")
    public Result<UvStatsVO> stats() {
        return Result.success(uvService.getUvStats());
    }
}
