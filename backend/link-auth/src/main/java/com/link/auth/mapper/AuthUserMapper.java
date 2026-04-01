package com.link.auth.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.link.auth.entity.SysUser;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 认证用户 Mapper
 */
@Mapper
public interface AuthUserMapper extends BaseMapper<SysUser> {

    @Select("SELECT * FROM sys_user WHERE username = #{username} AND deleted = 0")
    SysUser selectByUsername(@Param("username") String username);
}
