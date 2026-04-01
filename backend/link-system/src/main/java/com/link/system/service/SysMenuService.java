package com.link.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.link.system.entity.SysMenu;
import com.link.system.vo.MenuTreeVO;

import java.util.List;

/**
 * 菜单服务接口
 */
public interface SysMenuService extends IService<SysMenu> {

    /**
     * 获取菜单树
     */
    List<MenuTreeVO> getMenuTree();

    /**
     * 根据用户ID获取菜单树
     */
    List<MenuTreeVO> getMenuTreeByUserId(Long userId);

    /**
     * 创建菜单
     */
    void createMenu(SysMenu menu);

    /**
     * 更新菜单
     */
    void updateMenu(Long id, SysMenu menu);

    /**
     * 删除菜单
     */
    void deleteMenu(Long id);

    /**
     * 重置菜单数据为默认值
     */
    void resetMenus();
}
