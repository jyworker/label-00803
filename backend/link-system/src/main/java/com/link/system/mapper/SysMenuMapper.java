package com.link.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.link.system.entity.SysMenu;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 菜单 Mapper
 */
@Mapper
public interface SysMenuMapper extends BaseMapper<SysMenu> {

    /**
     * 根据用户ID查询菜单列表
     */
    @Select("""
            SELECT m.id, m.menu_name, m.parent_id, m.path, m.component, m.perms, 
                   m.icon, m.menu_type, m.sort, m.visible, m.status, m.deleted, 
                   m.create_time, m.update_time
            FROM sys_menu m
            WHERE m.id IN (
                SELECT DISTINCT rm.menu_id FROM sys_role_menu rm
                INNER JOIN sys_user_role ur ON rm.role_id = ur.role_id
                WHERE ur.user_id = #{userId}
            )
            AND m.status = 1 AND m.deleted = 0
            ORDER BY m.sort
            """)
    List<SysMenu> selectMenusByUserId(@Param("userId") Long userId);

    /**
     * 根据角色ID查询菜单ID列表
     */
    @Select("SELECT menu_id FROM sys_role_menu WHERE role_id = #{roleId}")
    List<Long> selectMenuIdsByRoleId(@Param("roleId") Long roleId);

    /**
     * 物理删除所有菜单（绕过逻辑删除）
     */
    @Delete("DELETE FROM sys_menu")
    void physicalDeleteAll();
}
