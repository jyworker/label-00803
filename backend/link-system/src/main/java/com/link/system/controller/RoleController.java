package com.link.system.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.link.common.annotation.Log;
import com.link.common.core.domain.PageQuery;
import com.link.common.core.domain.R;
import com.link.system.entity.SysRole;
import com.link.system.service.SysRoleService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 角色管理接口
 */
@RestController
@RequestMapping("/role")
@RequiredArgsConstructor
public class RoleController {

    private final SysRoleService roleService;

    /**
     * 分页查询角色
     */
    @GetMapping("/list")
    @SaCheckPermission("system:role:list")
    public R<IPage<SysRole>> list(PageQuery pageQuery,
                                   @RequestParam(required = false) String roleName) {
        return R.ok(roleService.pageRoles(pageQuery, roleName));
    }

    /**
     * 获取所有角色（下拉选择用）
     */
    @GetMapping("/all")
    public R<List<SysRole>> listAll() {
        return R.ok(roleService.listAllRoles());
    }

    /**
     * 新增角色
     */
    @PostMapping
    @SaCheckPermission("system:role:add")
    @Log(module = "角色管理", type = Log.OperationType.INSERT)
    public R<Void> create(@RequestBody SysRole role) {
        roleService.createRole(role);
        return R.ok();
    }

    /**
     * 更新角色
     */
    @PutMapping("/{id}")
    @SaCheckPermission("system:role:edit")
    @Log(module = "角色管理", type = Log.OperationType.UPDATE)
    public R<Void> update(@PathVariable Long id, @RequestBody SysRole role) {
        roleService.updateRole(id, role);
        return R.ok();
    }

    /**
     * 删除角色
     */
    @DeleteMapping("/{id}")
    @SaCheckPermission("system:role:delete")
    @Log(module = "角色管理", type = Log.OperationType.DELETE)
    public R<Void> delete(@PathVariable Long id) {
        roleService.deleteRole(id);
        return R.ok();
    }

    /**
     * 获取角色的菜单ID列表
     */
    @GetMapping("/{id}/menus")
    public R<List<Long>> getRoleMenus(@PathVariable Long id) {
        return R.ok(roleService.getRoleMenuIds(id));
    }

    /**
     * 分配菜单权限
     */
    @PutMapping("/{id}/menus")
    @SaCheckPermission("system:role:edit")
    @Log(module = "角色管理", type = Log.OperationType.UPDATE)
    public R<Void> assignMenus(@PathVariable Long id, @RequestBody List<Long> menuIds) {
        roleService.assignMenus(id, menuIds);
        return R.ok();
    }
}
