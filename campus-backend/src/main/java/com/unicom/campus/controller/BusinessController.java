package com.unicom.campus.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import cn.dev33.satoken.annotation.SaMode;
import com.unicom.campus.common.PageResult;
import com.unicom.campus.common.Result;
import com.unicom.campus.dto.BusinessQueryDTO;
import com.unicom.campus.dto.BusinessSubmitDTO;
import com.unicom.campus.dto.RejectDTO;
import com.unicom.campus.service.BusinessService;
import com.unicom.campus.vo.BusinessRecordVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 业务发展
 */
@RestController
@RequestMapping("/api/business")
@RequiredArgsConstructor
public class BusinessController {

    private final BusinessService businessService;

    /** 提交发展记录（队员/队长/社长） */
    @PostMapping("/submit")
    public Result<Void> submit(@Valid @RequestBody BusinessSubmitDTO dto) {
        businessService.submit(dto);
        return Result.success("提交成功，等待审核", null);
    }

    /** 我提交的记录 */
    @GetMapping("/my-list")
    public Result<PageResult<BusinessRecordVO>> myList(BusinessQueryDTO query) {
        return Result.success(businessService.myList(query));
    }

    /** 待审核列表（管理端/校园经理） */
    @SaCheckRole(value = {"PROVINCE_ADMIN", "CITY_ADMIN", "CAMPUS_MANAGER"}, mode = SaMode.OR)
    @GetMapping("/pending")
    public Result<PageResult<BusinessRecordVO>> pending(BusinessQueryDTO query) {
        return Result.success(businessService.pending(query));
    }

    /** 审核通过（触发佣金计算） */
    @SaCheckRole(value = {"PROVINCE_ADMIN", "CITY_ADMIN", "CAMPUS_MANAGER"}, mode = SaMode.OR)
    @PutMapping("/{id}/approve")
    public Result<Void> approve(@PathVariable Long id) {
        businessService.approve(id);
        return Result.success("审核通过", null);
    }

    /** 审核拒绝 */
    @SaCheckRole(value = {"PROVINCE_ADMIN", "CITY_ADMIN", "CAMPUS_MANAGER"}, mode = SaMode.OR)
    @PutMapping("/{id}/reject")
    public Result<Void> reject(@PathVariable Long id, @Valid @RequestBody RejectDTO dto) {
        businessService.reject(id, dto.getRejectReason());
        return Result.success("已拒绝", null);
    }

    /** 全量查询（管理端，多条件筛选） */
    @SaCheckRole(value = {"PROVINCE_ADMIN", "CITY_ADMIN", "CAMPUS_MANAGER"}, mode = SaMode.OR)
    @GetMapping("/list")
    public Result<PageResult<BusinessRecordVO>> list(BusinessQueryDTO query) {
        return Result.success(businessService.list(query));
    }
}
