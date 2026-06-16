package com.unicom.campus.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class RejectDTO {

    @NotBlank(message = "拒绝原因不能为空")
    private String rejectReason;
}
