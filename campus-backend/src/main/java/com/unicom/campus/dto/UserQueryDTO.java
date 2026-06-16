package com.unicom.campus.dto;

import lombok.Data;

@Data
public class UserQueryDTO {

    private Integer pageNum = 1;
    private Integer pageSize = 10;

    private String role;
    private Integer status;
    private String realName;
    private Long campusId;
}
