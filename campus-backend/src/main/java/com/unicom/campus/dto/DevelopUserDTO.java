package com.unicom.campus.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 成员端"发展成员"：社长发展队长 / 队长发展队员
 */
@Data
public class DevelopUserDTO {

    @NotBlank(message = "用户名不能为空")
    private String username;

    @NotBlank(message = "密码不能为空")
    private String password;

    @NotBlank(message = "姓名不能为空")
    private String realName;

    private String phone;
}
