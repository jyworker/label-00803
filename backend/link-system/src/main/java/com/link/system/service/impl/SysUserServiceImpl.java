package com.link.system.service.impl;

import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.digest.BCrypt;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.link.common.annotation.AuditLog;
import com.link.common.core.domain.PageQuery;
import com.link.common.exception.ServiceException;
import com.link.system.dto.UserCreateDTO;
import com.link.system.dto.UserUpdateDTO;
import com.link.system.entity.SysUser;
import com.link.system.entity.SysUserRole;
import com.link.system.mapper.SysUserMapper;
import com.link.system.mapper.SysUserRoleMapper;
import com.link.system.service.SysMenuService;
import com.link.system.service.SysUserService;
import com.link.system.vo.MenuTreeVO;
import com.link.system.vo.UserInfoVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 用户服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SysUserServiceImpl extends ServiceImpl<SysUserMapper, SysUser> implements SysUserService {

    private final SysUserRoleMapper userRoleMapper;
    private final SysMenuService menuService;

    @Override
    public SysUser getByUsername(String username) {
        return baseMapper.selectByUsername(username);
    }

    @Override
    public UserInfoVO getUserInfo(Long userId) {
        SysUser user = getById(userId);
        if (user == null) {
            throw new ServiceException("用户不存在");
        }

        List<String> roles = getRoleKeys(userId);
        List<String> permissions = getPermissions(userId);
        List<MenuTreeVO> menus = menuService.getMenuTreeByUserId(userId);

        UserInfoVO vo = new UserInfoVO();
        vo.setId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setNickname(user.getNickname());
        vo.setEmail(user.getEmail());
        vo.setPhone(user.getPhone());
        vo.setAvatar(user.getAvatar());
        vo.setGender(user.getGender());
        vo.setRoles(roles);
        vo.setPermissions(permissions);
        vo.setMenus(menus);

        return vo;
    }

    @Override
    public IPage<SysUser> pageUsers(PageQuery pageQuery, String username, Integer status) {
        Page<SysUser> page = new Page<>(pageQuery.getPageNum(), pageQuery.getPageSize());
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StrUtil.isNotBlank(username), SysUser::getUsername, username)
                .eq(status != null, SysUser::getStatus, status)
                .orderByDesc(SysUser::getCreateTime);
        return page(page, wrapper);
    }

    @Override
    @AuditLog(module = "用户管理", type = AuditLog.AuditType.INSERT, targetIdIndex = 0)
    @Transactional(rollbackFor = Exception.class)
    public void createUser(UserCreateDTO dto) {
        // 检查用户名是否存在
        if (getByUsername(dto.getUsername()) != null) {
            throw new ServiceException("用户名已存在");
        }

        SysUser user = new SysUser();
        user.setUsername(dto.getUsername());
        user.setPassword(BCrypt.hashpw(dto.getPassword()));
        user.setNickname(dto.getNickname());
        user.setEmail(dto.getEmail());
        user.setPhone(dto.getPhone());
        user.setGender(dto.getGender());
        user.setStatus(1);
        save(user);

        // 保存用户角色关联
        if (dto.getRoleIds() != null && !dto.getRoleIds().isEmpty()) {
            for (Long roleId : dto.getRoleIds()) {
                userRoleMapper.insert(new SysUserRole(user.getId(), roleId));
            }
        }

        log.info("创建用户成功: {}", user.getUsername());
    }

    @Override
    @AuditLog(module = "用户管理", type = AuditLog.AuditType.UPDATE, targetIdIndex = 0)
    @Transactional(rollbackFor = Exception.class)
    public void updateUser(Long id, UserUpdateDTO dto) {
        SysUser user = getById(id);
        if (user == null) {
            throw new ServiceException("用户不存在");
        }

        if (StrUtil.isNotBlank(dto.getNickname())) {
            user.setNickname(dto.getNickname());
        }
        if (StrUtil.isNotBlank(dto.getEmail())) {
            user.setEmail(dto.getEmail());
        }
        if (StrUtil.isNotBlank(dto.getPhone())) {
            user.setPhone(dto.getPhone());
        }
        if (dto.getGender() != null) {
            user.setGender(dto.getGender());
        }
        if (dto.getStatus() != null) {
            user.setStatus(dto.getStatus());
        }
        updateById(user);

        // 更新用户角色
        if (dto.getRoleIds() != null) {
            userRoleMapper.deleteByUserId(id);
            for (Long roleId : dto.getRoleIds()) {
                userRoleMapper.insert(new SysUserRole(id, roleId));
            }
        }

        log.info("更新用户成功: {}", user.getUsername());
    }

    @Override
    @AuditLog(module = "用户管理", type = AuditLog.AuditType.DELETE, targetIdIndex = 0)
    @Transactional(rollbackFor = Exception.class)
    public void deleteUser(Long id) {
        SysUser user = getById(id);
        if (user == null) {
            throw new ServiceException("用户不存在");
        }
        if ("admin".equals(user.getUsername())) {
            throw new ServiceException("不能删除管理员账号");
        }

        removeById(id);
        userRoleMapper.deleteByUserId(id);

        log.info("删除用户成功: {}", user.getUsername());
    }

    @Override
    public List<String> getRoleKeys(Long userId) {
        return baseMapper.selectRoleKeysByUserId(userId);
    }

    @Override
    public List<String> getPermissions(Long userId) {
        List<String> roles = getRoleKeys(userId);
        // 管理员拥有所有权限
        if (roles.contains("admin")) {
            return List.of("*:*:*");
        }
        return baseMapper.selectPermsByUserId(userId);
    }

    @Override
    public List<Long> getUserRoleIds(Long userId) {
        return userRoleMapper.selectRoleIdsByUserId(userId);
    }

    @Override
    @AuditLog(module = "用户管理", type = AuditLog.AuditType.UPDATE, targetIdIndex = 0)
    public void updatePassword(Long userId, String oldPassword, String newPassword) {
        SysUser user = getById(userId);
        if (user == null) {
            throw new ServiceException("用户不存在");
        }
        
        // 验证旧密码
        if (!BCrypt.checkpw(oldPassword, user.getPassword())) {
            throw new ServiceException("旧密码错误");
        }
        
        // 更新密码
        user.setPassword(BCrypt.hashpw(newPassword));
        updateById(user);
        
        log.info("用户修改密码成功: {}", user.getUsername());
    }
}
