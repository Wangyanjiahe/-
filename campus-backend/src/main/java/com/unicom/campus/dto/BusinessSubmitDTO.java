package com.unicom.campus.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class BusinessSubmitDTO {

    @NotBlank(message = "业务类型不能为空")
    private String businessType;

    @NotBlank(message = "客户姓名不能为空")
    private String customerName;

    @NotBlank(message = "客户手机号不能为空")
    private String customerPhone;

    private String customerIdCard;

    private String remark;
}
