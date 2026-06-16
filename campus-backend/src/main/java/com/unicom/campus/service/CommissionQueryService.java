package com.unicom.campus.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.unicom.campus.common.BusinessTypeEnum;
import com.unicom.campus.common.CurrentUser;
import com.unicom.campus.common.PageResult;
import com.unicom.campus.common.RoleEnum;
import com.unicom.campus.entity.BusinessRecord;
import com.unicom.campus.entity.CommissionConfig;
import com.unicom.campus.entity.CommissionRecord;
import com.unicom.campus.exception.BizException;
import com.unicom.campus.mapper.BusinessRecordMapper;
import com.unicom.campus.mapper.CommissionConfigMapper;
import com.unicom.campus.mapper.CommissionRecordMapper;
import com.unicom.campus.vo.CommissionRecordVO;
import com.unicom.campus.vo.CommissionStatsVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

/**
 * 佣金查询与配置
 */
@Service
@RequiredArgsConstructor
public class CommissionQueryService {

    private final CommissionRecordMapper commissionRecordMapper;
    private final CommissionConfigMapper commissionConfigMapper;
    private final BusinessRecordMapper businessRecordMapper;
    private final CurrentUser currentUser;
    private final SysLogService sysLogService;

    /** 我的佣金明细（支持时间范围） */
    public PageResult<CommissionRecordVO> my(Integer pageNum, Integer pageSize,
                                             String startDate, String endDate) {
        Long meId = currentUser.getId();
        LambdaQueryWrapper<CommissionRecord> wrapper = new LambdaQueryWrapper<CommissionRecord>()
                .eq(CommissionRecord::getUserId, meId);
        if (startDate != null && !startDate.isEmpty()) {
            wrapper.ge(CommissionRecord::getCreateTime,
                    LocalDateTime.of(LocalDate.parse(startDate), LocalTime.MIN));
        }
        if (endDate != null && !endDate.isEmpty()) {
            wrapper.le(CommissionRecord::getCreateTime,
                    LocalDateTime.of(LocalDate.parse(endDate), LocalTime.MAX));
        }
        wrapper.orderByDesc(CommissionRecord::getCreateTime);

        Page<CommissionRecord> page = commissionRecordMapper.selectPage(
                new Page<>(pageNum, pageSize), wrapper);

        Map<Long, BusinessRecord> brMap = businessRecordMap(page.getRecords());
        List<com.unicom.campus.vo.CommissionRecordVO> records = page.getRecords().stream()
                .map(cr -> toVO(cr, brMap.get(cr.getBusinessRecordId())))
                .collect(Collectors.toList());
        return PageResult.of(page.getTotal(), records);
    }

    /** 我的佣金统计 */
    public com.unicom.campus.vo.CommissionStatsVO myStats() {
        Long meId = currentUser.getId();
        List<CommissionRecord> all = commissionRecordMapper.selectList(
                new LambdaQueryWrapper<CommissionRecord>().eq(CommissionRecord::getUserId, meId));

        com.unicom.campus.vo.CommissionStatsVO vo = new com.unicom.campus.vo.CommissionStatsVO();
        BigDecimal total = BigDecimal.ZERO;
        BigDecimal monthTotal = BigDecimal.ZERO;
        String curMonth = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM"));
        Map<String, BigDecimal> monthly = new TreeMap<>();

        for (CommissionRecord cr : all) {
            total = total.add(cr.getAmount());
            String m = cr.getCreateTime() == null ? curMonth
                    : cr.getCreateTime().format(DateTimeFormatter.ofPattern("yyyy-MM"));
            monthly.merge(m, cr.getAmount(), BigDecimal::add);
            if (curMonth.equals(m)) {
                monthTotal = monthTotal.add(cr.getAmount());
            }
        }
        vo.setTotalAmount(total);
        vo.setMonthAmount(monthTotal);
        vo.setTotalCount((long) all.size());
        List<com.unicom.campus.vo.CommissionStatsVO.MonthItem> items = new ArrayList<>();
        monthly.forEach((k, v) -> items.add(new com.unicom.campus.vo.CommissionStatsVO.MonthItem(k, v)));
        vo.setMonthly(items);
        return vo;
    }

    /** 佣金配置列表 */
    public List<CommissionConfig> configList() {
        return commissionConfigMapper.selectList(
                new LambdaQueryWrapper<CommissionConfig>().orderByAsc(CommissionConfig::getId));
    }

    /** 修改佣金配置（省分管理员） */
    public void updateConfig(Long id, CommissionConfig dto) {
        CommissionConfig config = commissionConfigMapper.selectById(id);
        if (config == null) {
            throw new BizException("佣金配置不存在");
        }
        if (dto.getBaseAmount() != null) config.setBaseAmount(dto.getBaseAmount());
        if (dto.getPresidentRatio() != null) config.setPresidentRatio(dto.getPresidentRatio());
        if (dto.getCaptainRatio() != null) config.setCaptainRatio(dto.getCaptainRatio());
        if (dto.getMemberRatio() != null) config.setMemberRatio(dto.getMemberRatio());
        config.setUpdateTime(LocalDateTime.now());
        commissionConfigMapper.updateById(config);
        sysLogService.record("修改佣金配置", "修改" + config.getBusinessType() + "佣金规则");
    }

    // ============ 内部 ============

    private Map<Long, BusinessRecord> businessRecordMap(List<CommissionRecord> records) {
        if (records.isEmpty()) {
            return new HashMap<>();
        }
        List<Long> ids = records.stream().map(CommissionRecord::getBusinessRecordId)
                .distinct().collect(Collectors.toList());
        Map<Long, BusinessRecord> map = new HashMap<>();
        for (BusinessRecord br : businessRecordMapper.selectBatchIds(ids)) {
            map.put(br.getId(), br);
        }
        return map;
    }

    private com.unicom.campus.vo.CommissionRecordVO toVO(CommissionRecord cr, BusinessRecord br) {
        com.unicom.campus.vo.CommissionRecordVO vo = new com.unicom.campus.vo.CommissionRecordVO();
        vo.setId(cr.getId());
        vo.setBusinessRecordId(cr.getBusinessRecordId());
        vo.setRoleType(cr.getRoleType());
        try {
            vo.setRoleDesc(RoleEnum.valueOf(cr.getRoleType()).getDesc());
        } catch (Exception ignored) {
        }
        vo.setAmount(cr.getAmount());
        vo.setStatus(cr.getStatus());
        vo.setCreateTime(cr.getCreateTime());
        if (br != null) {
            vo.setBusinessType(br.getBusinessType());
            vo.setBusinessTypeDesc(BusinessTypeEnum.descOf(br.getBusinessType()));
            vo.setCustomerName(br.getCustomerName());
        }
        return vo;
    }
}
