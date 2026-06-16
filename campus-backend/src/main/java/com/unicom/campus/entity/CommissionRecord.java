package com.unicom.campus.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("commission_record")
public class CommissionRecord {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long businessRecordId;

    private Long userId;

    /** 角色: MEMBER,CAPTAIN,PRESIDENT */
    private String roleType;

    private BigDecimal amount;

    /** 状态: PENDING,SETTLED */
    private String status;

    private LocalDateTime createTime;
}
