package com.unicom.campus.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.unicom.campus.common.CurrentUser;
import com.unicom.campus.common.PageResult;
import com.unicom.campus.dto.BusinessQueryDTO;
import com.unicom.campus.dto.BusinessSubmitDTO;
import com.unicom.campus.entity.BusinessRecord;
import com.unicom.campus.entity.CommissionRecord;
import com.unicom.campus.entity.SysUser;
import com.unicom.campus.exception.BizException;
import com.unicom.campus.mapper.BusinessRecordMapper;
import com.unicom.campus.mapper.CommissionRecordMapper;
import com.unicom.campus.mapper.SysUserMapper;
import com.unicom.campus.vo.BusinessRecordVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BusinessService {

    private final BusinessRecordMapper businessRecordMapper;
    private final CommissionRecordMapper commissionRecordMapper;
    private final SysUserMapper sysUserMapper;
    private final CurrentUser currentUser;
    private final CommissionService commissionService;
    private final SysLogService sysLogService;

    /** 提交发展记录 */
    public void submit(BusinessSubmitDTO dto) {
        SysUser me = currentUser.get();
        BusinessRecord record = new BusinessRecord();
        record.setSubmitterId(me.getId());
        record.setBusinessType(dto.getBusinessType());
        record.setCustomerName(dto.getCustomerName());
        record.setCustomerPhone(dto.getCustomerPhone());
        record.setCustomerIdCard(dto.getCustomerIdCard());
        record.setRemark(dto.getRemark());
        record.setStatus("PENDING");
        record.setCreateTime(LocalDateTime.now());
        record.setUpdateTime(LocalDateTime.now());
        businessRecordMapper.insert(record);
        sysLogService.record("提交业务", "提交" + dto.getBusinessType() + "业务: " + dto.getCustomerName());
    }

    /** 我提交的记录 */
    public PageResult<BusinessRecordVO> myList(BusinessQueryDTO query) {
        Long meId = currentUser.getId();
        LambdaQueryWrapper<BusinessRecord> wrapper = baseWrapper(query)
                .eq(BusinessRecord::getSubmitterId, meId);
        Page<BusinessRecord> page = businessRecordMapper.selectPage(
                new Page<>(query.getPageNum(), query.getPageSize()), wrapper);
        return toVOPage(page, meId);
    }

    /** 待审核列表（管理端/校园经理） */
    public PageResult<BusinessRecordVO> pending(BusinessQueryDTO query) {
        query.setStatus("PENDING");
        LambdaQueryWrapper<BusinessRecord> wrapper = baseWrapper(query);
        Page<BusinessRecord> page = businessRecordMapper.selectPage(
                new Page<>(query.getPageNum(), query.getPageSize()), wrapper);
        return toVOPage(page, null);
    }

    /** 全量查询（管理端） */
    public PageResult<BusinessRecordVO> list(BusinessQueryDTO query) {
        LambdaQueryWrapper<BusinessRecord> wrapper = baseWrapper(query);
        Page<BusinessRecord> page = businessRecordMapper.selectPage(
                new Page<>(query.getPageNum(), query.getPageSize()), wrapper);
        return toVOPage(page, null);
    }

    /** 审核通过：更新状态并触发佣金计算（同一事务） */
    @Transactional(rollbackFor = Exception.class)
    public void approve(Long id) {
        BusinessRecord record = businessRecordMapper.selectById(id);
        if (record == null) {
            throw new BizException("业务记录不存在");
        }
        if (!"PENDING".equals(record.getStatus())) {
            throw new BizException("该记录已审核，无法重复操作");
        }
        record.setStatus("APPROVED");
        record.setReviewerId(currentUser.getId());
        record.setReviewTime(LocalDateTime.now());
        record.setUpdateTime(LocalDateTime.now());
        businessRecordMapper.updateById(record);

        // 触发佣金计算
        commissionService.calculate(id);

        sysLogService.record("审核通过", "审核通过业务ID: " + id);
    }

    /** 审核拒绝 */
    public void reject(Long id, String reason) {
        BusinessRecord record = businessRecordMapper.selectById(id);
        if (record == null) {
            throw new BizException("业务记录不存在");
        }
        if (!"PENDING".equals(record.getStatus())) {
            throw new BizException("该记录已审核，无法重复操作");
        }
        record.setStatus("REJECTED");
        record.setRejectReason(reason);
        record.setReviewerId(currentUser.getId());
        record.setReviewTime(LocalDateTime.now());
        record.setUpdateTime(LocalDateTime.now());
        businessRecordMapper.updateById(record);
        sysLogService.record("审核拒绝", "拒绝业务ID: " + id + "，原因: " + reason);
    }

    // ============ 内部辅助 ============

    private LambdaQueryWrapper<BusinessRecord> baseWrapper(BusinessQueryDTO query) {
        LambdaQueryWrapper<BusinessRecord> wrapper = new LambdaQueryWrapper<>();
        if (query.getBusinessType() != null && !query.getBusinessType().isEmpty()) {
            wrapper.eq(BusinessRecord::getBusinessType, query.getBusinessType());
        }
        if (query.getStatus() != null && !query.getStatus().isEmpty()) {
            wrapper.eq(BusinessRecord::getStatus, query.getStatus());
        }
        if (query.getCustomerName() != null && !query.getCustomerName().isEmpty()) {
            wrapper.like(BusinessRecord::getCustomerName, query.getCustomerName());
        }
        if (query.getSubmitterId() != null) {
            wrapper.eq(BusinessRecord::getSubmitterId, query.getSubmitterId());
        }
        if (query.getStartDate() != null && !query.getStartDate().isEmpty()) {
            wrapper.ge(BusinessRecord::getCreateTime,
                    LocalDateTime.of(LocalDate.parse(query.getStartDate()), LocalTime.MIN));
        }
        if (query.getEndDate() != null && !query.getEndDate().isEmpty()) {
            wrapper.le(BusinessRecord::getCreateTime,
                    LocalDateTime.of(LocalDate.parse(query.getEndDate()), LocalTime.MAX));
        }
        wrapper.orderByDesc(BusinessRecord::getCreateTime);
        return wrapper;
    }

    private PageResult<BusinessRecordVO> toVOPage(Page<BusinessRecord> page, Long commissionUserId) {
        Map<Long, String> nameMap = nameMap();
        // 当前查看人在这些记录中的佣金
        Map<Long, BigDecimal> commissionMap = new HashMap<>();
        if (commissionUserId != null && !page.getRecords().isEmpty()) {
            List<Long> recordIds = page.getRecords().stream()
                    .map(BusinessRecord::getId).collect(Collectors.toList());
            List<CommissionRecord> crs = commissionRecordMapper.selectList(
                    new LambdaQueryWrapper<CommissionRecord>()
                            .eq(CommissionRecord::getUserId, commissionUserId)
                            .in(CommissionRecord::getBusinessRecordId, recordIds));
            for (CommissionRecord cr : crs) {
                commissionMap.merge(cr.getBusinessRecordId(), cr.getAmount(), BigDecimal::add);
            }
        }

        List<BusinessRecordVO> records = page.getRecords().stream().map(r -> {
            BusinessRecordVO vo = BusinessRecordVO.from(r);
            vo.setSubmitterName(nameMap.get(r.getSubmitterId()));
            if (r.getReviewerId() != null) {
                vo.setReviewerName(nameMap.get(r.getReviewerId()));
            }
            if (commissionUserId != null) {
                vo.setMyCommission(commissionMap.getOrDefault(r.getId(), BigDecimal.ZERO));
            }
            return vo;
        }).collect(Collectors.toList());
        return PageResult.of(page.getTotal(), records);
    }

    private Map<Long, String> nameMap() {
        Map<Long, String> map = new HashMap<>();
        for (SysUser u : sysUserMapper.selectList(new LambdaQueryWrapper<>())) {
            map.put(u.getId(), u.getRealName());
        }
        return map;
    }
}
