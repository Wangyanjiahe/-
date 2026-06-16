package com.unicom.campus.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.unicom.campus.common.RoleEnum;
import com.unicom.campus.entity.BusinessRecord;
import com.unicom.campus.entity.CommissionConfig;
import com.unicom.campus.entity.CommissionRecord;
import com.unicom.campus.entity.SysUser;
import com.unicom.campus.exception.BizException;
import com.unicom.campus.mapper.BusinessRecordMapper;
import com.unicom.campus.mapper.CommissionConfigMapper;
import com.unicom.campus.mapper.CommissionRecordMapper;
import com.unicom.campus.mapper.SysUserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

/**
 * 佣金计算服务
 */
@Service
@RequiredArgsConstructor
public class CommissionService {

    private final BusinessRecordMapper businessRecordMapper;
    private final CommissionConfigMapper commissionConfigMapper;
    private final CommissionRecordMapper commissionRecordMapper;
    private final SysUserMapper sysUserMapper;

    /**
     * 计算并生成佣金结算记录（在审核通过的事务中调用）。
     * 规则：
     *  1. 提交人（队员）佣金 = base × member_ratio
     *  2. 提交人上级（队长）佣金 = base × captain_ratio
     *  3. 队长上级（社长）佣金 = base × president_ratio
     */
    @Transactional(rollbackFor = Exception.class)
    public void calculate(Long businessRecordId) {
        BusinessRecord record = businessRecordMapper.selectById(businessRecordId);
        if (record == null) {
            throw new BizException("业务记录不存在");
        }
        // 防止重复结算
        Long existed = commissionRecordMapper.selectCount(new LambdaQueryWrapper<CommissionRecord>()
                .eq(CommissionRecord::getBusinessRecordId, businessRecordId));
        if (existed != null && existed > 0) {
            return;
        }

        CommissionConfig config = commissionConfigMapper.selectOne(
                new LambdaQueryWrapper<CommissionConfig>()
                        .eq(CommissionConfig::getBusinessType, record.getBusinessType()));
        if (config == null) {
            throw new BizException("未找到对应业务类型的佣金配置");
        }

        SysUser submitter = sysUserMapper.selectById(record.getSubmitterId());
        if (submitter == null) {
            throw new BizException("提交人不存在");
        }

        BigDecimal base = config.getBaseAmount();

        // 1. 提交人（队员份额）
        saveCommission(businessRecordId, submitter.getId(),
                RoleEnum.MEMBER.name(), calc(base, config.getMemberRatio()));

        // 2. 提交人上级（队长份额）
        SysUser captain = submitter.getParentId() == null ? null
                : sysUserMapper.selectById(submitter.getParentId());
        if (captain != null) {
            saveCommission(businessRecordId, captain.getId(),
                    RoleEnum.CAPTAIN.name(), calc(base, config.getCaptainRatio()));

            // 3. 队长上级（社长份额）
            SysUser president = captain.getParentId() == null ? null
                    : sysUserMapper.selectById(captain.getParentId());
            if (president != null) {
                saveCommission(businessRecordId, president.getId(),
                        RoleEnum.PRESIDENT.name(), calc(base, config.getPresidentRatio()));
            }
        }
    }

    private BigDecimal calc(BigDecimal base, BigDecimal ratio) {
        return base.multiply(ratio).setScale(2, RoundingMode.HALF_UP);
    }

    private void saveCommission(Long businessRecordId, Long userId, String roleType, BigDecimal amount) {
        CommissionRecord cr = new CommissionRecord();
        cr.setBusinessRecordId(businessRecordId);
        cr.setUserId(userId);
        cr.setRoleType(roleType);
        cr.setAmount(amount);
        cr.setStatus("SETTLED");
        cr.setCreateTime(LocalDateTime.now());
        commissionRecordMapper.insert(cr);
    }
}
