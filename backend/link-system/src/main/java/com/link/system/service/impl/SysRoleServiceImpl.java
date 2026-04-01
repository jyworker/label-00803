package com.link.system.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.link.common.annotation.AuditLog;
import com.link.common.core.domain.PageQuery;
import com.link.common.exception.ServiceException;
import com.link.system.entity.SysRole;
import com.link.system.entity.SysRoleMenu;
import com.link.system.mapper.SysRoleMapper;
import com.link.system.mapper.SysRoleMenuMapper;
import com.link.system.service.SysRoleService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 角色服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SysRoleServiceImpl extends ServiceImpl<SysRoleMapper, SysRole> implements SysRoleService {

    private final SysRoleMenuMapper roleMenuMapper;

    @Override
    public IPage<SysRole> pageRoles(PageQuery pageQuery, String roleName) {
        Page<SysRole> page = new Page<>(pageQuery.getPageNum(), pageQuery.getPageSize());
        LambdaQueryWrapper<SysRole> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StrUtil.isNotBlank(roleName), SysRole::getRoleName, roleName)
                .orderByAsc(SysRole::getSort);
        return page(page, wrapper);
    }

    @Override
    public List<SysRole> listAllRoles() {
        return list(new LambdaQueryWrapper<SysRole>()
                .eq(SysRole::getStatus, 1)
                .orderByAsc(SysRole::getSort));
    }

    @Override
    @AuditLog(module = "角色管理", type = AuditLog.AuditType.INSERT, targetIdIndex = 0)
    public void createRole(SysRole role) {
        // 检查角色标识是否存在
        long count = count(new LambdaQueryWrapper<SysRole>().eq(SysRole::getRoleKey, role.getRoleKey()));
        if (count > 0) {
            throw new ServiceException("角色标识已存在");
        }
        role.setStatus(1);
        save(role);
        log.info("创建角色成功: {}", role.getRoleName());
    }

    @Override
    @AuditLog(module = "角色管理", type = AuditLog.AuditType.UPDATE, targetIdIndex = 0)
    public void updateRole(Long id, SysRole role) {
        SysRole existing = getById(id);
        if (existing == null) {
            throw new ServiceException("角色不存在");
        }
        if ("admin".equals(existing.getRoleKey())) {
            throw new ServiceException("不能修改管理员角色");
        }
        role.setId(id);
        updateById(role);
        log.info("更新角色成功: {}", role.getRoleName());
    }

    @Override
    @AuditLog(module = "角色管理", type = AuditLog.AuditType.DELETE, targetIdIndex = 0)
    @Transactional(rollbackFor = Exception.class)
    public void deleteRole(Long id) {
        SysRole role = getById(id);
        if (role == null) {
            throw new ServiceException("角色不存在");
        }
        if ("admin".equals(role.getRoleKey())) {
            throw new ServiceException("不能删除管理员角色");
        }
        removeById(id);
        roleMenuMapper.deleteByRoleId(id);
        log.info("删除角色成功: {}", role.getRoleName());
    }

    @Override
    @AuditLog(module = "角色管理", type = AuditLog.AuditType.UPDATE, targetIdIndex = 0)
    @Transactional(rollbackFor = Exception.class)
    public void assignMenus(Long roleId, List<Long> menuIds) {
        SysRole role = getById(roleId);
        if (role == null) {
            throw new ServiceException("角色不存在");
        }

        roleMenuMapper.deleteByRoleId(roleId);
        if (menuIds != null && !menuIds.isEmpty()) {
            for (Long menuId : menuIds) {
                roleMenuMapper.insert(new SysRoleMenu(roleId, menuId));
            }
        }
        log.info("分配角色菜单成功: roleId={}, menuCount={}", roleId, menuIds != null ? menuIds.size() : 0);
    }

    @Override
    public List<Long> getRoleMenuIds(Long roleId) {
        return roleMenuMapper.selectMenuIdsByRoleId(roleId);
    }
}
