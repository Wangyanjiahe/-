package com.unicom.campus.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import lombok.Data;

@Data
@ColumnWidth(18)
public class BusinessExportVO {

    @ExcelProperty("记录ID")
    private Long id;

    @ExcelProperty("提交人")
    private String submitterName;

    @ExcelProperty("业务类型")
    private String businessTypeDesc;

    @ExcelProperty("客户姓名")
    private String customerName;

    @ExcelProperty("客户手机号")
    private String customerPhone;

    @ExcelProperty("状态")
    private String statusDesc;

    @ExcelProperty("拒绝原因")
    private String rejectReason;

    @ExcelProperty("审核人")
    private String reviewerName;

    @ExcelProperty("提交时间")
    private String createTime;
}
