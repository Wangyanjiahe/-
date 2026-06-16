package com.unicom.campus.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.unicom.campus.common.BusinessTypeEnum;
import com.unicom.campus.common.CurrentUser;
import com.unicom.campus.common.RoleEnum;
import com.unicom.campus.entity.BusinessRecord;
import com.unicom.campus.entity.SysUser;
import com.unicom.campus.mapper.BusinessRecordMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import com.unicom.campus.vo.NoticeVO;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 消息通知服务。
 * - 管理端：待审核业务作为通知
 * - 成员端：自己提交的、近7天内已审核（通过/拒绝）的业务作为通知
 */
@Service
@RequiredArgsConstructor
public class NoticeService {

    private final BusinessRecordMapper businessRecordMapper;
    private final CurrentUser currentUser;

    public List<NoticeVO> unread() {
        SysUser me = currentUser.get();
        List<NoticeVO> result = new ArrayList<>();

        if (RoleEnum.isAdmin(me.getRole())) {
            List<BusinessRecord> pending = businessRecordMapper.selectList(
                    new LambdaQueryWrapper<BusinessRecord>()
                            .eq(BusinessRecord::getStatus, "PENDING")
                            .orderByDesc(BusinessRecord::getCreateTime)
                            .last("limit 20"));
            for (BusinessRecord r : pending) {
                result.add(new NoticeVO(r.getId(), "PENDING", "待审核业务",
                        BusinessTypeEnum.descOf(r.getBusinessType()) + " · 客户" + r.getCustomerName(),
                        r.getCreateTime()));
            }
        } else {
            LocalDateTime since = LocalDateTime.now().minusDays(7);
            List<BusinessRecord> reviewed = businessRecordMapper.selectList(
                    new LambdaQueryWrapper<BusinessRecord>()
                            .eq(BusinessRecord::getSubmitterId, me.getId())
                            .in(BusinessRecord::getStatus, "APPROVED", "REJECTED")
                            .ge(BusinessRecord::getReviewTime, since)
                            .orderByDesc(BusinessRecord::getReviewTime)
                            .last("limit 20"));
            for (BusinessRecord r : reviewed) {
                boolean approved = "APPROVED".equals(r.getStatus());
                result.add(new NoticeVO(r.getId(),
                        approved ? "APPROVE" : "REJECT",
                        approved ? "业务审核通过" : "业务审核被拒绝",
                        BusinessTypeEnum.descOf(r.getBusinessType()) + " · 客户" + r.getCustomerName()
                                + (approved ? "" : "，原因：" + r.getRejectReason()),
                        r.getReviewTime()));
            }
        }
        return result;
    }
}
