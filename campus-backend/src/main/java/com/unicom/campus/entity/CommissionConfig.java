package com.unicom.campus.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("commission_config")
public class CommissionConfig {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 业务类型: MOBILE,BROADBAND,SECONDARY */
    private String businessType;

    private BigDecimal baseAmount;

    private BigDecimal presidentRatio;

    private BigDecimal captainRatio;

    private BigDecimal memberRatio;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
