package com.unicom.campus.vo;

import com.unicom.campus.common.RoleEnum;
import com.unicom.campus.entity.SysUser;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 层级树节点
 */
@Data
public class UserTreeVO {

    private Long id;
    private String username;
    private String realName;
    private String phone;
    private String role;
    private String roleDesc;
    private Integer status;
    private Long parentId;
    private List<UserTreeVO> children = new ArrayList<>();

    public static UserTreeVO from(SysUser u) {
        UserTreeVO vo = new UserTreeVO();
        vo.setId(u.getId());
        vo.setUsername(u.getUsername());
        vo.setRealName(u.getRealName());
        vo.setPhone(u.getPhone());
        vo.setRole(u.getRole());
        try {
            vo.setRoleDesc(RoleEnum.valueOf(u.getRole()).getDesc());
        } catch (Exception ignored) {
        }
        vo.setStatus(u.getStatus());
        vo.setParentId(u.getParentId());
        return vo;
    }
}
