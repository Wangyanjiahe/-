package com.unicom.campus.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import cn.dev33.satoken.annotation.SaMode;
import com.unicom.campus.common.PageResult;
import com.unicom.campus.common.Result;
import com.unicom.campus.entity.Campus;
import com.unicom.campus.entity.SysLog;
import com.unicom.campus.service.SystemService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 系统管理
 */
@RestController
@RequestMapping("/api/system")
@RequiredArgsConstructor
public class SystemController {

    private final SystemService systemService;

    /** 操作日志分页查询（管理端） */
    @SaCheckRole(value = {"PROVINCE_ADMIN", "CITY_ADMIN", "CAMPUS_MANAGER"}, mode = SaMode.OR)
    @GetMapping("/logs")
    public Result<PageResult<SysLog>> logs(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String action) {
        return Result.success(systemService.logs(pageNum, pageSize, username, action));
    }

    /** 校园列表（所有登录用户可用，用于下拉选择） */
    @GetMapping("/campus/list")
    public Result<List<Campus>> campusList() {
        return Result.success(systemService.campusList());
    }
}
