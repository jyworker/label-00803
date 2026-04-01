package com.link.system.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.link.common.annotation.Log;
import com.link.common.core.domain.R;
import com.link.system.entity.SysMenu;
import com.link.system.service.SysMenuService;
import com.link.system.vo.MenuTreeVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 菜单管理接口
 */
@RestController
@RequestMapping("/menu")
@RequiredArgsConstructor
public class MenuController {

    private final SysMenuService menuService;

    /**
     * 获取菜单树
     */
    @GetMapping("/tree")
    @SaCheckPermission("system:menu:list")
    public R<List<MenuTreeVO>> tree() {
        return R.ok(menuService.getMenuTree());
    }

    /**
     * 新增菜单
     */
    @PostMapping
    @SaCheckPermission("system:menu:add")
    @Log(module = "菜单管理", type = Log.OperationType.INSERT)
    public R<Void> create(@RequestBody SysMenu menu) {
        menuService.createMenu(menu);
        return R.ok();
    }

    /**
     * 更新菜单
     */
    @PutMapping("/{id}")
    @SaCheckPermission("system:menu:edit")
    @Log(module = "菜单管理", type = Log.OperationType.UPDATE)
    public R<Void> update(@PathVariable Long id, @RequestBody SysMenu menu) {
        menuService.updateMenu(id, menu);
        return R.ok();
    }

    /**
     * 删除菜单
     */
    @DeleteMapping("/{id}")
    @SaCheckPermission("system:menu:delete")
    @Log(module = "菜单管理", type = Log.OperationType.DELETE)
    public R<Void> delete(@PathVariable Long id) {
        menuService.deleteMenu(id);
        return R.ok();
    }

    /**
     * 重置菜单数据
     */
    @PostMapping("/reset")
    @SaCheckPermission("system:menu:edit")
    @Log(module = "菜单管理", type = Log.OperationType.UPDATE)
    public R<Void> reset() {
        menuService.resetMenus();
        return R.ok();
    }
}
