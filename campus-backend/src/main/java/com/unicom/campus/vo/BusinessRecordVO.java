package com.unicom.campus.vo;

import com.unicom.campus.common.BusinessTypeEnum;
import com.unicom.campus.entity.BusinessRecord;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class BusinessRecordVO {

    private Long id;
    private Long submitterId;
    private String submitterName;
    private String businessType;
    private String businessTypeDesc;
    private String customerName;
    private String customerPhone;
    private String customerIdCard;
    private String status;
    private String statusDesc;
    private String rejectReason;
    private Long reviewerId;
    private String reviewerName;
    private LocalDateTime reviewTime;
    private String remark;
    private LocalDateTime createTime;

    /** 当前查看人在该笔业务中获得的佣金（我提交/我的业绩用） */
    private BigDecimal myCommission;

    public static BusinessRecordVO from(BusinessRecord r) {
        BusinessRecordVO vo = new BusinessRecordVO();
        vo.setId(r.getId());
        vo.setSubmitterId(r.getSubmitterId());
        vo.setBusinessType(r.getBusinessType());
        vo.setBusinessTypeDesc(BusinessTypeEnum.descOf(r.getBusinessType()));
        vo.setCustomerName(r.getCustomerName());
        vo.setCustomerPhone(r.getCustomerPhone());
        vo.setCustomerIdCard(r.getCustomerIdCard());
        vo.setStatus(r.getStatus());
        vo.setStatusDesc(statusDesc(r.getStatus()));
        vo.setRejectReason(r.getRejectReason());
        vo.setReviewerId(r.getReviewerId());
        vo.setReviewTime(r.getReviewTime());
        vo.setRemark(r.getRemark());
        vo.setCreateTime(r.getCreateTime());
        return vo;
    }

    private static String statusDesc(String status) {
        if (status == null) return "";
        return switch (status) {
            case "PENDING" -> "待审核";
            case "APPROVED" -> "已通过";
            case "REJECTED" -> "已拒绝";
            default -> status;
        };
    }
}
