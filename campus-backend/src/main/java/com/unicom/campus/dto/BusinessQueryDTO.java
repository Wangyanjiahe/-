package com.unicom.campus.dto;

import lombok.Data;

@Data
public class BusinessQueryDTO {

    private Integer pageNum = 1;
    private Integer pageSize = 10;

    private String businessType;
    private String status;
    private String customerName;
    private Long submitterId;
    private String startDate;
    private String endDate;
}
