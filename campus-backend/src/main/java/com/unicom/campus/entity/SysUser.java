package com.unicom.campus.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("sys_user")
public class SysUser {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String username;

    private String password;

    private String realName;

    private String phone;

    /** 角色: PROVINCE_ADMIN,CITY_ADMIN,CAMPUS_MANAGER,PRESIDENT,CAPTAIN,MEMBER */
    private String role;

    private Long parentId;

    private Long campusId;

    /** 状态: 0禁用 1启用 */
    private Integer status;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
