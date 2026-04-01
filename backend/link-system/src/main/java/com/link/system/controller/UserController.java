package com.link.system.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.link.common.annotation.Log;
import com.link.common.core.domain.PageQuery;
import com.link.common.core.domain.R;
import com.link.common.utils.SecurityUtils;
import com.link.system.dto.UserCreateDTO;
import com.link.system.dto.UserUpdateDTO;
import com.link.system.entity.SysUser;
import com.link.system.service.SysUserService;
import com.link.system.vo.UserInfoVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 用户管理接口
 */
@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserController {

    private final SysUserService userService;

    /**
     * 获取当前用户信息
     */
    @GetMapping("/info")
    public R<UserInfoVO> getUserInfo() {
        Long userId = SecurityUtils.getUserId();
        return R.ok(userService.getUserInfo(userId));
    }

    /**
     * 分页查询用户
     */
    @GetMapping("/list")
    @SaCheckPermission("system:user:list")
    public R<IPage<SysUser>> list(PageQuery pageQuery,
                                   @RequestParam(required = false) String username,
                                   @RequestParam(required = false) Integer status) {
        return R.ok(userService.pageUsers(pageQuery, username, status));
    }

    /**
     * 新增用户
     */
    @PostMapping
    @SaCheckPermission("system:user:add")
    @Log(module = "用户管理", type = Log.OperationType.INSERT)
    public R<Void> create(@Valid @RequestBody UserCreateDTO dto) {
        userService.createUser(dto);
        return R.ok();
    }

    /**
     * 更新用户
     */
    @PutMapping("/{id}")
    @SaCheckPermission("system:user:edit")
    @Log(module = "用户管理", type = Log.OperationType.UPDATE)
    public R<Void> update(@PathVariable Long id, @RequestBody UserUpdateDTO dto) {
        userService.updateUser(id, dto);
        return R.ok();
    }

    /**
     * 删除用户
     */
    @DeleteMapping("/{id}")
    @SaCheckPermission("system:user:delete")
    @Log(module = "用户管理", type = Log.OperationType.DELETE)
    public R<Void> delete(@PathVariable Long id) {
        userService.deleteUser(id);
        return R.ok();
    }

    /**
     * 获取用户角色ID列表
     */
    @GetMapping("/{id}/roles")
    public R<java.util.List<Long>> getUserRoles(@PathVariable Long id) {
        return R.ok(userService.getUserRoleIds(id));
    }

    /**
     * 更新个人信息
     */
    @PutMapping("/profile")
    @Log(module = "个人中心", type = Log.OperationType.UPDATE)
    public R<Void> updateProfile(@RequestBody UserUpdateDTO dto) {
        Long userId = SecurityUtils.getUserId();
        userService.updateUser(userId, dto);
        return R.ok();
    }

    /**
     * 修改密码
     */
    @PutMapping("/password")
    @Log(module = "个人中心", type = Log.OperationType.UPDATE)
    public R<Void> updatePassword(@RequestBody java.util.Map<String, String> params) {
        Long userId = SecurityUtils.getUserId();
        String oldPassword = params.get("oldPassword");
        String newPassword = params.get("newPassword");
        userService.updatePassword(userId, oldPassword, newPassword);
        return R.ok();
    }
}
