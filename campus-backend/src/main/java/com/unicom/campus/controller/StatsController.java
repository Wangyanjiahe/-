package com.unicom.campus.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import cn.dev33.satoken.annotation.SaMode;
import com.unicom.campus.common.Result;
import com.unicom.campus.service.StatsService;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 统计报表
 */
@RestController
@RequestMapping("/api/stats")
@RequiredArgsConstructor
@SaCheckRole(value = {"PROVINCE_ADMIN", "CITY_ADMIN", "CAMPUS_MANAGER"}, mode = SaMode.OR)
public class StatsController {

    private final StatsService statsService;

    /** 总览 */
    @GetMapping("/overview")
    public Result<Map<String, Object>> overview() {
        return Result.success(statsService.overview());
    }

    /** 按校园统计 */
    @GetMapping("/by-campus")
    public Result<List<Map<String, Object>>> byCampus() {
        return Result.success(statsService.byCampus());
    }

    /** 按时间统计 day/week/month */
    @GetMapping("/by-time")
    public Result<List<Map<String, Object>>> byTime(
            @RequestParam(defaultValue = "day") String granularity) {
        return Result.success(statsService.byTime(granularity));
    }

    /** 按人员统计 */
    @GetMapping("/by-person")
    public Result<List<Map<String, Object>>> byPerson() {
        return Result.success(statsService.byPerson());
    }

    /** 导出业务发展记录 Excel，range=month/quarter/all */
    @GetMapping("/export/business")
    public void exportBusiness(HttpServletResponse response,
                               @RequestParam(defaultValue = "all") String range) throws Exception {
        statsService.exportBusiness(response, range);
    }

    /** 导出佣金结算明细 Excel，range=month/quarter/all */
    @GetMapping("/export/commission")
    public void exportCommission(HttpServletResponse response,
                                 @RequestParam(defaultValue = "all") String range) throws Exception {
        statsService.exportCommission(response, range);
    }
}
