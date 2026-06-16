package com.unicom.campus.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import cn.dev33.satoken.annotation.SaMode;
import com.unicom.campus.common.PageResult;
import com.unicom.campus.common.Result;
import com.unicom.campus.dto.DevelopUserDTO;
import com.unicom.campus.dto.UserQueryDTO;
import com.unicom.campus.dto.UserSaveDTO;
import com.unicom.campus.service.UserService;
import com.unicom.campus.vo.UserTreeVO;
import com.unicom.campus.vo.UserVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 用户管理
 */
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    /** 分页查询 */
    @SaCheckRole(value = {"PROVINCE_ADMIN", "CITY_ADMIN", "CAMPUS_MANAGER"}, mode = SaMode.OR)
    @GetMapping("/list")
    public Result<PageResult<UserVO>> list(UserQueryDTO query) {
        return Result.success(userService.page(query));
    }

    /** 新增用户 */
    @SaCheckRole(value = {"PROVINCE_ADMIN", "CITY_ADMIN", "CAMPUS_MANAGER"}, mode = SaMode.OR)
    @PostMapping
    public Result<Void> create(@Valid @RequestBody UserSaveDTO dto) {
        dto.setId(null);
        userService.save(dto);
        return Result.success("新增成功", null);
    }

    /** 修改用户 */
    @SaCheckRole(value = {"PROVINCE_ADMIN", "CITY_ADMIN", "CAMPUS_MANAGER"}, mode = SaMode.OR)
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody UserSaveDTO dto) {
        dto.setId(id);
        userService.save(dto);
        return Result.success("修改成功", null);
    }

    /** 删除用户 */
    @SaCheckRole(value = {"PROVINCE_ADMIN", "CITY_ADMIN", "CAMPUS_MANAGER"}, mode = SaMode.OR)
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        userService.delete(id);
        return Result.success("删除成功", null);
    }

    /** 启用/禁用 */
    @SaCheckRole(value = {"PROVINCE_ADMIN", "CITY_ADMIN", "CAMPUS_MANAGER"}, mode = SaMode.OR)
    @PutMapping("/{id}/status")
    public Result<Void> changeStatus(@PathVariable Long id, @RequestParam Integer status) {
        userService.changeStatus(id, status);
        return Result.success("操作成功", null);
    }

    /** 当前用户下级层级树 */
    @GetMapping("/tree")
    public Result<List<UserTreeVO>> tree() {
        return Result.success(userService.tree());
    }

    /** 成员端：发展下级成员 */
    @PostMapping("/develop")
    public Result<Void> develop(@Valid @RequestBody DevelopUserDTO dto) {
        userService.develop(dto);
        return Result.success("发展成功", null);
    }

    /** 我的上级链路 */
    @GetMapping("/my-chain")
    public Result<List<UserVO>> myChain() {
        return Result.success(userService.myChain());
    }
}
