package com.link.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.link.system.entity.SysUser;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 用户 Mapper
 */
@Mapper
public interface SysUserMapper extends BaseMapper<SysUser> {

    /**
     * 根据用户名查询用户
     */
    @Select("SELECT * FROM sys_user WHERE username = #{username} AND deleted = 0")
    SysUser selectByUsername(@Param("username") String username);

    /**
     * 查询用户角色标识列表
     */
    @Select("""
            SELECT r.role_key FROM sys_role r
            INNER JOIN sys_user_role ur ON r.id = ur.role_id
            WHERE ur.user_id = #{userId} AND r.status = 1 AND r.deleted = 0
            """)
    List<String> selectRoleKeysByUserId(@Param("userId") Long userId);

    /**
     * 查询用户权限标识列表
     */
    @Select("""
            SELECT DISTINCT m.perms FROM sys_menu m
            INNER JOIN sys_role_menu rm ON m.id = rm.menu_id
            INNER JOIN sys_user_role ur ON rm.role_id = ur.role_id
            WHERE ur.user_id = #{userId} AND m.status = 1 AND m.deleted = 0 AND m.perms IS NOT NULL AND m.perms != ''
            """)
    List<String> selectPermsByUserId(@Param("userId") Long userId);
}
