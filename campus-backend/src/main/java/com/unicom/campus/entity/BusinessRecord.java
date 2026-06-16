package com.unicom.campus.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("business_record")
public class BusinessRecord {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long submitterId;

    /** 业务类型: MOBILE,BROADBAND,SECONDARY */
    private String businessType;

    private String customerName;

    private String customerPhone;

    private String customerIdCard;

    /** 状态: PENDING,APPROVED,REJECTED */
    private String status;

    private String rejectReason;

    private Long reviewerId;

    private LocalDateTime reviewTime;

    private String remark;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
