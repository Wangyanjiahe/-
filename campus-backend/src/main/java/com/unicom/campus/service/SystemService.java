package com.unicom.campus.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.unicom.campus.common.PageResult;
import com.unicom.campus.entity.Campus;
import com.unicom.campus.entity.SysLog;
import com.unicom.campus.mapper.CampusMapper;
import com.unicom.campus.mapper.SysLogMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 系统管理服务
 */
@Service
@RequiredArgsConstructor
public class SystemService {

    private final SysLogMapper sysLogMapper;
    private final CampusMapper campusMapper;

    /** 操作日志分页 */
    public PageResult<SysLog> logs(Integer pageNum, Integer pageSize, String username, String action) {
        LambdaQueryWrapper<SysLog> wrapper = new LambdaQueryWrapper<>();
        if (username != null && !username.isEmpty()) {
            wrapper.like(SysLog::getUsername, username);
        }
        if (action != null && !action.isEmpty()) {
            wrapper.like(SysLog::getAction, action);
        }
        wrapper.orderByDesc(SysLog::getCreateTime);
        Page<SysLog> page = sysLogMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
        return PageResult.of(page);
    }

    /** 校园列表 */
    public List<Campus> campusList() {
        return campusMapper.selectList(new LambdaQueryWrapper<Campus>().orderByAsc(Campus::getId));
    }
}
