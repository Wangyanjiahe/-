package com.unicom.campus.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class UserSaveDTO {

    /** 修改时必填 */
    private Long id;

    @NotBlank(message = "用户名不能为空")
    private String username;

    /** 新增时必填，修改时为空表示不改密码 */
    private String password;

    private String realName;

    private String phone;

    @NotBlank(message = "角色不能为空")
    private String role;

    private Long parentId;

    private Long campusId;

    private Integer status;
}
