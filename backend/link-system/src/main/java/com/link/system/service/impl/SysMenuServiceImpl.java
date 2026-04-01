package com.link.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.link.common.annotation.AuditLog;
import com.link.common.exception.ServiceException;
import com.link.system.entity.SysMenu;
import com.link.system.entity.SysRoleMenu;
import com.link.system.mapper.SysMenuMapper;
import com.link.system.mapper.SysRoleMenuMapper;
import com.link.system.service.SysMenuService;
import com.link.system.vo.MenuTreeVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 菜单服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SysMenuServiceImpl extends ServiceImpl<SysMenuMapper, SysMenu> implements SysMenuService {

    private final SysRoleMenuMapper roleMenuMapper;

    @Override
    public List<MenuTreeVO> getMenuTree() {
        // 管理页面查询所有菜单，不过滤状态
        List<SysMenu> menus = list(new LambdaQueryWrapper<SysMenu>()
                .orderByAsc(SysMenu::getSort));
        return buildTree(menus, 0L);
    }

    @Override
    public List<MenuTreeVO> getMenuTreeByUserId(Long userId) {
        List<SysMenu> menus = baseMapper.selectMenusByUserId(userId);
        return buildTree(menus, 0L);
    }

    @Override
    @AuditLog(module = "菜单管理", type = AuditLog.AuditType.INSERT, targetIdIndex = 0)
    public void createMenu(SysMenu menu) {
        menu.setStatus(1);
        save(menu);
        log.info("创建菜单成功: {}", menu.getMenuName());
    }

    @Override
    @AuditLog(module = "菜单管理", type = AuditLog.AuditType.UPDATE, targetIdIndex = 0)
    public void updateMenu(Long id, SysMenu menu) {
        SysMenu existing = getById(id);
        if (existing == null) {
            throw new ServiceException("菜单不存在");
        }
        menu.setId(id);
        updateById(menu);
        log.info("更新菜单成功: {}", menu.getMenuName());
    }

    @Override
    @AuditLog(module = "菜单管理", type = AuditLog.AuditType.DELETE, targetIdIndex = 0)
    public void deleteMenu(Long id) {
        // 检查是否有子菜单
        long count = count(new LambdaQueryWrapper<SysMenu>().eq(SysMenu::getParentId, id));
        if (count > 0) {
            throw new ServiceException("存在子菜单，无法删除");
        }
        removeById(id);
        log.info("删除菜单成功: id={}", id);
    }

    @Override
    @AuditLog(module = "菜单管理", type = AuditLog.AuditType.UPDATE)
    @Transactional(rollbackFor = Exception.class)
    public void resetMenus() {
        // 清空角色-菜单关联（物理删除）
        roleMenuMapper.delete(new LambdaQueryWrapper<>());
        
        // 物理删除所有菜单（绕过逻辑删除）
        baseMapper.physicalDeleteAll();
        
        // 重新插入默认菜单
        List<SysMenu> defaultMenus = getDefaultMenus();
        saveBatch(defaultMenus);
        
        // 为 admin 角色（id=1）分配所有菜单权限
        for (SysMenu menu : defaultMenus) {
            roleMenuMapper.insert(new SysRoleMenu(1L, menu.getId()));
        }
        
        // 为普通用户角色（id=2）分配 AI 助手权限
        roleMenuMapper.insert(new SysRoleMenu(2L, 2L));
        roleMenuMapper.insert(new SysRoleMenu(2L, 201L));
        
        log.info("菜单数据已重置，共恢复 {} 条记录，并已为角色分配权限", defaultMenus.size());
    }

    private List<SysMenu> getDefaultMenus() {
        List<SysMenu> menus = new ArrayList<>();
        
        // 控制台（仅管理员）
        menus.add(createMenu(100L, "控制台", 0L, "/dashboard", "dashboard/index", "system:dashboard", "Monitor", "C", 0));
        
        // 系统管理
        menus.add(createMenu(1L, "系统管理", 0L, "/system", "", "", "Setting", "M", 1));
        menus.add(createMenu(101L, "用户管理", 1L, "user", "system/user/index", "system:user:list", "User", "C", 1));
        menus.add(createMenu(102L, "角色管理", 1L, "role", "system/role/index", "system:role:list", "UserFilled", "C", 2));
        menus.add(createMenu(103L, "菜单管理", 1L, "menu", "system/menu/index", "system:menu:list", "Menu", "C", 3));
        
        // 用户管理按钮
        menus.add(createMenu(1011L, "用户新增", 101L, "", "", "system:user:add", "", "F", 1));
        menus.add(createMenu(1012L, "用户修改", 101L, "", "", "system:user:edit", "", "F", 2));
        menus.add(createMenu(1013L, "用户删除", 101L, "", "", "system:user:delete", "", "F", 3));
        
        // 角色管理按钮
        menus.add(createMenu(1021L, "角色新增", 102L, "", "", "system:role:add", "", "F", 1));
        menus.add(createMenu(1022L, "角色修改", 102L, "", "", "system:role:edit", "", "F", 2));
        menus.add(createMenu(1023L, "角色删除", 102L, "", "", "system:role:delete", "", "F", 3));
        
        // 菜单管理按钮
        menus.add(createMenu(1031L, "菜单新增", 103L, "", "", "system:menu:add", "", "F", 1));
        menus.add(createMenu(1032L, "菜单修改", 103L, "", "", "system:menu:edit", "", "F", 2));
        menus.add(createMenu(1033L, "菜单删除", 103L, "", "", "system:menu:delete", "", "F", 3));
        
        // AI 助手
        menus.add(createMenu(2L, "AI 助手", 0L, "/ai", "", "", "ChatDotRound", "M", 2));
        menus.add(createMenu(201L, "AI 对话", 2L, "chat", "ai/chat/index", "", "ChatLineRound", "C", 1));
        
        return menus;
    }

    private SysMenu createMenu(Long id, String menuName, Long parentId, String path, 
                               String component, String perms, String icon, String menuType, int sort) {
        SysMenu menu = new SysMenu();
        menu.setId(id);
        menu.setMenuName(menuName);
        menu.setParentId(parentId);
        menu.setPath(path);
        menu.setComponent(component);
        menu.setPerms(perms);
        menu.setIcon(icon);
        menu.setMenuType(menuType);
        menu.setSort(sort);
        menu.setVisible(1);
        menu.setStatus(1);
        menu.setDeleted(0);
        return menu;
    }

    private List<MenuTreeVO> buildTree(List<SysMenu> menus, Long parentId) {
        return menus.stream()
                .filter(m -> parentId.equals(m.getParentId()))
                .map(m -> {
                    MenuTreeVO vo = new MenuTreeVO();
                    vo.setId(m.getId());
                    vo.setMenuName(m.getMenuName());
                    vo.setParentId(m.getParentId());
                    vo.setPath(m.getPath());
                    vo.setComponent(m.getComponent());
                    vo.setPerms(m.getPerms());
                    vo.setIcon(m.getIcon());
                    vo.setMenuType(m.getMenuType());
                    vo.setSort(m.getSort());
                    vo.setVisible(m.getVisible());
                    vo.setStatus(m.getStatus());
                    vo.setChildren(buildTree(menus, m.getId()));
                    return vo;
                })
                .collect(Collectors.toList());
    }
}
