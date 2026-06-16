package com.unicom.campus.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class CommissionRecordVO {

    private Long id;
    private Long businessRecordId;
    private String businessType;
    private String businessTypeDesc;
    private String customerName;
    private String roleType;
    private String roleDesc;
    private BigDecimal amount;
    private String status;
    private LocalDateTime createTime;
}
