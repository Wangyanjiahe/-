package com.unicom.campus.common;

import lombok.Getter;

/**
 * 用户角色
 */
@Getter
public enum RoleEnum {
    PROVINCE_ADMIN("省分管理员"),
    CITY_ADMIN("地市管理员"),
    CAMPUS_MANAGER("校园经理"),
    PRESIDENT("社长"),
    CAPTAIN("队长"),
    MEMBER("队员");

    private final String desc;

    RoleEnum(String desc) {
        this.desc = desc;
    }

    /** 是否为管理端角色 */
    public static boolean isAdmin(String role) {
        return PROVINCE_ADMIN.name().equals(role)
                || CITY_ADMIN.name().equals(role)
                || CAMPUS_MANAGER.name().equals(role);
    }
}
