package com.link.system.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.link.common.core.domain.PageQuery;
import com.link.system.entity.SysUser;
import com.link.system.vo.UserInfoVO;
import com.link.system.dto.UserCreateDTO;
import com.link.system.dto.UserUpdateDTO;

import java.util.List;

/**
 * 用户服务接口
 */
public interface SysUserService extends IService<SysUser> {

    /**
     * 根据用户名查询用户
     */
    SysUser getByUsername(String username);

    /**
     * 获取用户信息（含角色、权限）
     */
    UserInfoVO getUserInfo(Long userId);

    /**
     * 分页查询用户
     */
    IPage<SysUser> pageUsers(PageQuery pageQuery, String username, Integer status);

    /**
     * 创建用户
     */
    void createUser(UserCreateDTO dto);

    /**
     * 更新用户
     */
    void updateUser(Long id, UserUpdateDTO dto);

    /**
     * 删除用户
     */
    void deleteUser(Long id);

    /**
     * 获取用户角色标识列表
     */
    List<String> getRoleKeys(Long userId);

    /**
     * 获取用户权限标识列表
     */
    List<String> getPermissions(Long userId);

    /**
     * 获取用户角色ID列表
     */
    List<Long> getUserRoleIds(Long userId);

    /**
     * 修改密码
     */
    void updatePassword(Long userId, String oldPassword, String newPassword);
}
