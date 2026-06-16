package com.unicom.campus.common;

import lombok.Getter;

/**
 * 业务类型
 */
@Getter
public enum BusinessTypeEnum {
    MOBILE("移网业务"),
    BROADBAND("宽带业务"),
    SECONDARY("二次业务");

    private final String desc;

    BusinessTypeEnum(String desc) {
        this.desc = desc;
    }

    public static String descOf(String type) {
        try {
            return valueOf(type).getDesc();
        } catch (Exception e) {
            return type;
        }
    }
}
