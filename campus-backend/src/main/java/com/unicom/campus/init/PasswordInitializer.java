package com.unicom.campus.init;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.unicom.campus.common.PasswordUtil;
import com.unicom.campus.entity.SysUser;
import com.unicom.campus.mapper.SysUserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.ApplicationArguments;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 启动时将 data.sql 写入的明文密码自动加密为 BCrypt（只处理未加密的）
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class PasswordInitializer implements ApplicationRunner {

    private final SysUserMapper sysUserMapper;

    @Override
    public void run(ApplicationArguments args) {
        List<SysUser> users = sysUserMapper.selectList(new LambdaQueryWrapper<>());
        int count = 0;
        for (SysUser user : users) {
            if (!PasswordUtil.isEncoded(user.getPassword())) {
                user.setPassword(PasswordUtil.encode(user.getPassword()));
                sysUserMapper.updateById(user);
                count++;
            }
        }
        if (count > 0) {
            log.info("PasswordInitializer: 已加密 {} 个用户的明文密码", count);
        }
    }
}
