package com.unicom.campus.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import com.unicom.campus.common.PageResult;
import com.unicom.campus.common.Result;
import com.unicom.campus.entity.CommissionConfig;
import com.unicom.campus.service.CommissionQueryService;
import com.unicom.campus.vo.CommissionRecordVO;
import com.unicom.campus.vo.CommissionStatsVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 佣金模块
 */
@RestController
@RequestMapping("/api/commission")
@RequiredArgsConstructor
public class CommissionController {

    private final CommissionQueryService commissionQueryService;

    /** 我的佣金明细 */
    @GetMapping("/my")
    public Result<PageResult<CommissionRecordVO>> my(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        return Result.success(commissionQueryService.my(pageNum, pageSize, startDate, endDate));
    }

    /** 我的佣金统计 */
    @GetMapping("/my-stats")
    public Result<CommissionStatsVO> myStats() {
        return Result.success(commissionQueryService.myStats());
    }

    /** 佣金规则配置列表 */
    @GetMapping("/config")
    public Result<List<CommissionConfig>> config() {
        return Result.success(commissionQueryService.configList());
    }

    /** 修改佣金规则（省分管理员） */
    @SaCheckRole("PROVINCE_ADMIN")
    @PutMapping("/config/{id}")
    public Result<Void> updateConfig(@PathVariable Long id, @RequestBody CommissionConfig dto) {
        commissionQueryService.updateConfig(id, dto);
        return Result.success("修改成功", null);
    }
}
