package com.unicom.campus.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import lombok.Data;

import java.math.BigDecimal;

@Data
@ColumnWidth(18)
public class CommissionExportVO {

    @ExcelProperty("结算ID")
    private Long id;

    @ExcelProperty("获得人")
    private String userName;

    @ExcelProperty("角色")
    private String roleDesc;

    @ExcelProperty("业务类型")
    private String businessTypeDesc;

    @ExcelProperty("客户姓名")
    private String customerName;

    @ExcelProperty("佣金金额")
    private BigDecimal amount;

    @ExcelProperty("状态")
    private String status;

    @ExcelProperty("结算时间")
    private String createTime;
}
