package com.unicom.campus.common;

import cn.dev33.satoken.stp.StpUtil;
import com.unicom.campus.entity.SysUser;
import com.unicom.campus.exception.BizException;
import com.unicom.campus.mapper.SysUserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * 当前登录用户工具
 */
@Component
@RequiredArgsConstructor
public class CurrentUser {

    private final SysUserMapper sysUserMapper;

    /** 当前登录用户ID */
    public Long getId() {
        return StpUtil.getLoginIdAsLong();
    }

    /** 当前登录用户实体 */
    public SysUser get() {
        SysUser user = sysUserMapper.selectById(getId());
        if (user == null) {
            throw new BizException(401, "登录用户不存在");
        }
        return user;
    }

    /** 当前用户角色 */
    public String getRole() {
        return get().getRole();
    }
}
