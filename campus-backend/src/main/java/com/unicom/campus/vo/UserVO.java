package com.unicom.campus.vo;

import com.unicom.campus.common.RoleEnum;
import com.unicom.campus.entity.SysUser;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户视图（不含密码）
 */
@Data
public class UserVO {

    private Long id;
    private String username;
    private String realName;
    private String phone;
    private String role;
    private String roleDesc;
    private Long parentId;
    private String parentName;
    private Long campusId;
    private String campusName;
    private Integer status;
    private LocalDateTime createTime;

    public static UserVO from(SysUser u) {
        UserVO vo = new UserVO();
        vo.setId(u.getId());
        vo.setUsername(u.getUsername());
        vo.setRealName(u.getRealName());
        vo.setPhone(u.getPhone());
        vo.setRole(u.getRole());
        try {
            vo.setRoleDesc(RoleEnum.valueOf(u.getRole()).getDesc());
        } catch (Exception ignored) {
        }
        vo.setParentId(u.getParentId());
        vo.setCampusId(u.getCampusId());
        vo.setStatus(u.getStatus());
        vo.setCreateTime(u.getCreateTime());
        return vo;
    }
}
