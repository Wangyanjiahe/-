package com.unicom.campus.service;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.unicom.campus.common.CurrentUser;
import com.unicom.campus.common.PasswordUtil;
import com.unicom.campus.dto.LoginDTO;
import com.unicom.campus.dto.PasswordDTO;
import com.unicom.campus.entity.Campus;
import com.unicom.campus.entity.SysUser;
import com.unicom.campus.exception.BizException;
import com.unicom.campus.mapper.CampusMapper;
import com.unicom.campus.mapper.SysUserMapper;
import com.unicom.campus.vo.LoginVO;
import com.unicom.campus.vo.UserVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final SysUserMapper sysUserMapper;
    private final CampusMapper campusMapper;
    private final CurrentUser currentUser;
    private final SysLogService sysLogService;

    /** 登录 */
    public LoginVO login(LoginDTO dto) {
        SysUser user = sysUserMapper.selectOne(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, dto.getUsername()));
        if (user == null) {
            throw new BizException("用户名或密码错误");
        }
        if (!PasswordUtil.matches(dto.getPassword(), user.getPassword())) {
            throw new BizException("用户名或密码错误");
        }
        if (user.getStatus() != null && user.getStatus() == 0) {
            throw new BizException("账号已被禁用，请联系管理员");
        }

        StpUtil.login(user.getId());
        StpUtil.getSession().set("username", user.getUsername());

        sysLogService.record(user.getId(), user.getUsername(), "登录", "用户登录系统");

        LoginVO vo = new LoginVO();
        vo.setToken(StpUtil.getTokenValue());
        vo.setUser(buildUserVO(user));
        return vo;
    }

    /** 当前登录用户信息 */
    public UserVO me() {
        return buildUserVO(currentUser.get());
    }

    /** 登出 */
    public void logout() {
        sysLogService.record("登出", "用户退出系统");
        StpUtil.logout();
    }

    /** 修改密码 */
    public void changePassword(PasswordDTO dto) {
        SysUser user = currentUser.get();
        if (!PasswordUtil.matches(dto.getOldPassword(), user.getPassword())) {
            throw new BizException("原密码不正确");
        }
        user.setPassword(PasswordUtil.encode(dto.getNewPassword()));
        user.setUpdateTime(LocalDateTime.now());
        sysUserMapper.updateById(user);
        sysLogService.record("修改密码", "用户修改了登录密码");
    }

    /** 组装用户VO，补全上级名称和校园名称 */
    private UserVO buildUserVO(SysUser user) {
        UserVO vo = UserVO.from(user);
        if (user.getParentId() != null) {
            SysUser parent = sysUserMapper.selectById(user.getParentId());
            if (parent != null) {
                vo.setParentName(parent.getRealName());
            }
        }
        if (user.getCampusId() != null) {
            Campus campus = campusMapper.selectById(user.getCampusId());
            if (campus != null) {
                vo.setCampusName(campus.getName());
            }
        }
        return vo;
    }
}
