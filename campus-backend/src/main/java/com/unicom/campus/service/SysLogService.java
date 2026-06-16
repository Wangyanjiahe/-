package com.unicom.campus.service;

import cn.dev33.satoken.stp.StpUtil;
import com.unicom.campus.entity.SysLog;
import com.unicom.campus.mapper.SysLogMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import jakarta.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;

/**
 * 操作日志服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SysLogService {

    private final SysLogMapper sysLogMapper;

    /**
     * 记录操作日志（异常不影响主流程）
     */
    public void record(String action, String detail) {
        try {
            SysLog sysLog = new SysLog();
            if (StpUtil.isLogin()) {
                sysLog.setUserId(StpUtil.getLoginIdAsLong());
                Object name = StpUtil.getSession().get("username");
                sysLog.setUsername(name == null ? null : name.toString());
            }
            sysLog.setAction(action);
            sysLog.setDetail(detail);
            sysLog.setIp(getIp());
            sysLog.setCreateTime(LocalDateTime.now());
            sysLogMapper.insert(sysLog);
        } catch (Exception e) {
            log.warn("记录操作日志失败: {}", e.getMessage());
        }
    }

    /** 记录指定用户的操作日志（用于登录时） */
    public void record(Long userId, String username, String action, String detail) {
        try {
            SysLog sysLog = new SysLog();
            sysLog.setUserId(userId);
            sysLog.setUsername(username);
            sysLog.setAction(action);
            sysLog.setDetail(detail);
            sysLog.setIp(getIp());
            sysLog.setCreateTime(LocalDateTime.now());
            sysLogMapper.insert(sysLog);
        } catch (Exception e) {
            log.warn("记录操作日志失败: {}", e.getMessage());
        }
    }

    private String getIp() {
        try {
            ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attrs == null) {
                return null;
            }
            HttpServletRequest request = attrs.getRequest();
            String ip = request.getHeader("X-Forwarded-For");
            if (ip == null || ip.isEmpty()) {
                ip = request.getRemoteAddr();
            }
            return ip;
        } catch (Exception e) {
            return null;
        }
    }
}
