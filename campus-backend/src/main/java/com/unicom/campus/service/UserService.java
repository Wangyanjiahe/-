package com.unicom.campus.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.unicom.campus.common.CurrentUser;
import com.unicom.campus.common.PageResult;
import com.unicom.campus.common.PasswordUtil;
import com.unicom.campus.common.RoleEnum;
import com.unicom.campus.dto.DevelopUserDTO;
import com.unicom.campus.dto.UserQueryDTO;
import com.unicom.campus.dto.UserSaveDTO;
import com.unicom.campus.entity.Campus;
import com.unicom.campus.entity.SysUser;
import com.unicom.campus.exception.BizException;
import com.unicom.campus.mapper.CampusMapper;
import com.unicom.campus.mapper.SysUserMapper;
import com.unicom.campus.vo.UserTreeVO;
import com.unicom.campus.vo.UserVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserService {

    private final SysUserMapper sysUserMapper;
    private final CampusMapper campusMapper;
    private final CurrentUser currentUser;
    private final SysLogService sysLogService;

    /** 分页查询（按当前用户数据范围） */
    public PageResult<UserVO> page(UserQueryDTO query) {
        Set<Long> scopeIds = visibleUserIds();

        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        if (scopeIds != null) {
            if (scopeIds.isEmpty()) {
                return PageResult.of(0L, new ArrayList<>());
            }
            wrapper.in(SysUser::getId, scopeIds);
        }
        if (query.getRole() != null && !query.getRole().isEmpty()) {
            wrapper.eq(SysUser::getRole, query.getRole());
        }
        if (query.getStatus() != null) {
            wrapper.eq(SysUser::getStatus, query.getStatus());
        }
        if (query.getRealName() != null && !query.getRealName().isEmpty()) {
            wrapper.like(SysUser::getRealName, query.getRealName());
        }
        if (query.getCampusId() != null) {
            wrapper.eq(SysUser::getCampusId, query.getCampusId());
        }
        wrapper.orderByDesc(SysUser::getCreateTime);

        Page<SysUser> page = sysUserMapper.selectPage(
                new Page<>(query.getPageNum(), query.getPageSize()), wrapper);

        Map<Long, String> nameMap = allNameMap();
        Map<Long, String> campusMap = campusNameMap();
        List<UserVO> records = page.getRecords().stream().map(u -> {
            UserVO vo = UserVO.from(u);
            if (u.getParentId() != null) {
                vo.setParentName(nameMap.get(u.getParentId()));
            }
            if (u.getCampusId() != null) {
                vo.setCampusName(campusMap.get(u.getCampusId()));
            }
            return vo;
        }).collect(Collectors.toList());

        return PageResult.of(page.getTotal(), records);
    }

    /** 新增/修改用户（管理端） */
    public void save(UserSaveDTO dto) {
        boolean isNew = dto.getId() == null;
        // 用户名唯一校验
        SysUser exist = sysUserMapper.selectOne(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, dto.getUsername()));
        if (exist != null && (isNew || !exist.getId().equals(dto.getId()))) {
            throw new BizException("用户名已存在");
        }

        SysUser user = isNew ? new SysUser() : sysUserMapper.selectById(dto.getId());
        if (user == null) {
            throw new BizException("用户不存在");
        }
        user.setUsername(dto.getUsername());
        user.setRealName(dto.getRealName());
        user.setPhone(dto.getPhone());
        user.setRole(dto.getRole());
        user.setParentId(dto.getParentId());
        user.setCampusId(dto.getCampusId());
        user.setStatus(dto.getStatus() == null ? 1 : dto.getStatus());

        if (isNew) {
            if (dto.getPassword() == null || dto.getPassword().isEmpty()) {
                throw new BizException("新增用户必须设置密码");
            }
            user.setPassword(PasswordUtil.encode(dto.getPassword()));
            user.setCreateTime(LocalDateTime.now());
            user.setUpdateTime(LocalDateTime.now());
            sysUserMapper.insert(user);
            sysLogService.record("新增用户", "新增用户: " + dto.getUsername());
        } else {
            if (dto.getPassword() != null && !dto.getPassword().isEmpty()) {
                user.setPassword(PasswordUtil.encode(dto.getPassword()));
            }
            user.setUpdateTime(LocalDateTime.now());
            sysUserMapper.updateById(user);
            sysLogService.record("修改用户", "修改用户: " + dto.getUsername());
        }
    }

    /** 删除用户 */
    public void delete(Long id) {
        if (id.equals(currentUser.getId())) {
            throw new BizException("不能删除自己");
        }
        Long childCount = sysUserMapper.selectCount(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getParentId, id));
        if (childCount != null && childCount > 0) {
            throw new BizException("该用户存在下级成员，无法删除");
        }
        SysUser user = sysUserMapper.selectById(id);
        sysUserMapper.deleteById(id);
        sysLogService.record("删除用户", "删除用户: " + (user == null ? id : user.getUsername()));
    }

    /** 启用/禁用 */
    public void changeStatus(Long id, Integer status) {
        SysUser user = sysUserMapper.selectById(id);
        if (user == null) {
            throw new BizException("用户不存在");
        }
        user.setStatus(status);
        user.setUpdateTime(LocalDateTime.now());
        sysUserMapper.updateById(user);
        sysLogService.record("修改状态", (status == 1 ? "启用" : "禁用") + "用户: " + user.getUsername());
    }

    /** 当前用户下级层级树 */
    public List<UserTreeVO> tree() {
        SysUser me = currentUser.get();
        List<SysUser> all = sysUserMapper.selectList(new LambdaQueryWrapper<>());
        Map<Long, List<SysUser>> childrenMap = new HashMap<>();
        for (SysUser u : all) {
            childrenMap.computeIfAbsent(u.getParentId(), k -> new ArrayList<>()).add(u);
        }
        UserTreeVO root = buildTree(me, childrenMap);
        return root.getChildren();
    }

    /** 成员端发展下级 */
    public void develop(DevelopUserDTO dto) {
        SysUser me = currentUser.get();
        String childRole;
        if (RoleEnum.PRESIDENT.name().equals(me.getRole())) {
            childRole = RoleEnum.CAPTAIN.name();
        } else if (RoleEnum.CAPTAIN.name().equals(me.getRole())) {
            childRole = RoleEnum.MEMBER.name();
        } else {
            throw new BizException("只有社长或队长可以发展下级成员");
        }
        SysUser exist = sysUserMapper.selectOne(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, dto.getUsername()));
        if (exist != null) {
            throw new BizException("用户名已存在");
        }
        SysUser child = new SysUser();
        child.setUsername(dto.getUsername());
        child.setPassword(PasswordUtil.encode(dto.getPassword()));
        child.setRealName(dto.getRealName());
        child.setPhone(dto.getPhone());
        child.setRole(childRole);
        child.setParentId(me.getId());
        child.setCampusId(me.getCampusId());
        child.setStatus(1);
        child.setCreateTime(LocalDateTime.now());
        child.setUpdateTime(LocalDateTime.now());
        sysUserMapper.insert(child);
        sysLogService.record("发展成员", "发展下级: " + dto.getRealName() + "(" + childRole + ")");
    }

    /** 我的上级链路（成员端个人中心展示） */
    public List<UserVO> myChain() {
        List<UserVO> chain = new ArrayList<>();
        SysUser cur = currentUser.get();
        Map<Long, String> campusMap = campusNameMap();
        Long pid = cur.getParentId();
        int guard = 0;
        while (pid != null && guard++ < 20) {
            SysUser parent = sysUserMapper.selectById(pid);
            if (parent == null) {
                break;
            }
            UserVO vo = UserVO.from(parent);
            if (parent.getCampusId() != null) {
                vo.setCampusName(campusMap.get(parent.getCampusId()));
            }
            chain.add(vo);
            pid = parent.getParentId();
        }
        return chain;
    }

    // ============ 内部辅助 ============

    private UserTreeVO buildTree(SysUser node, Map<Long, List<SysUser>> childrenMap) {
        UserTreeVO vo = UserTreeVO.from(node);
        List<SysUser> children = childrenMap.get(node.getId());
        if (children != null) {
            for (SysUser c : children) {
                vo.getChildren().add(buildTree(c, childrenMap));
            }
        }
        return vo;
    }

    /**
     * 当前用户可见的用户ID集合。
     * 省分管理员返回 null 表示不限制（可见全部）；
     * 其余角色返回自身子树（不含自己）。
     */
    private Set<Long> visibleUserIds() {
        SysUser me = currentUser.get();
        if (RoleEnum.PROVINCE_ADMIN.name().equals(me.getRole())) {
            return null;
        }
        List<SysUser> all = sysUserMapper.selectList(new LambdaQueryWrapper<>());
        Map<Long, List<SysUser>> childrenMap = new HashMap<>();
        for (SysUser u : all) {
            childrenMap.computeIfAbsent(u.getParentId(), k -> new ArrayList<>()).add(u);
        }
        Set<Long> ids = new LinkedHashSet<>();
        collectDescendants(me.getId(), childrenMap, ids);
        return ids;
    }

    private void collectDescendants(Long pid, Map<Long, List<SysUser>> childrenMap, Set<Long> ids) {
        List<SysUser> children = childrenMap.get(pid);
        if (children == null) {
            return;
        }
        for (SysUser c : children) {
            if (ids.add(c.getId())) {
                collectDescendants(c.getId(), childrenMap, ids);
            }
        }
    }

    private Map<Long, String> allNameMap() {
        return sysUserMapper.selectList(new LambdaQueryWrapper<>()).stream()
                .collect(HashMap::new, (m, u) -> m.put(u.getId(), u.getRealName()), HashMap::putAll);
    }

    private Map<Long, String> campusNameMap() {
        Map<Long, String> map = new HashMap<>();
        for (Campus c : campusMapper.selectList(new LambdaQueryWrapper<>())) {
            map.put(c.getId(), c.getName());
        }
        return map;
    }
}
