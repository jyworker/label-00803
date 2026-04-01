package com.link.auth.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.link.auth.entity.SysUserSocial;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 用户社交账号 Mapper
 */
@Mapper
public interface SysUserSocialMapper extends BaseMapper<SysUserSocial> {

    @Select("SELECT * FROM sys_user_social WHERE social_type = #{socialType} AND social_id = #{socialId}")
    SysUserSocial selectBySocial(@Param("socialType") String socialType, @Param("socialId") String socialId);
}
