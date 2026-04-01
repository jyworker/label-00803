package com.link.auth.service;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.crypto.digest.BCrypt;
import com.link.auth.dto.LoginDTO;
import com.link.auth.entity.SysUser;
import com.link.auth.mapper.AuthUserMapper;
import com.link.auth.vo.LoginVO;
import com.link.common.annotation.AuditLog;
import com.link.common.annotation.Log;
import com.link.common.exception.ServiceException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 认证服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthUserMapper userMapper;

    /**
     * 用户名密码登录
     */
    @AuditLog(module = "认证", operation = "登录", description = "用户登录")
    @Log(module = "认证", type = Log.OperationType.LOGIN)
    public LoginVO login(LoginDTO dto) {
        // 查询用户
        SysUser user = userMapper.selectByUsername(dto.getUsername());
        if (user == null) {
            throw new ServiceException("用户名或密码错误");
        }

        // 验证密码
        if (!BCrypt.checkpw(dto.getPassword(), user.getPassword())) {
            throw new ServiceException("用户名或密码错误");
        }

        // 检查状态
        if (user.getStatus() != 1) {
            throw new ServiceException("账号已被禁用");
        }

        // 登录
        StpUtil.login(user.getId());

        LoginVO vo = new LoginVO();
        vo.setAccessToken(StpUtil.getTokenValue());
        vo.setExpiresIn(StpUtil.getTokenTimeout());

        log.info("用户登录成功: {}", user.getUsername());
        return vo;
    }

    /**
     * 退出登录
     */
    @AuditLog(module = "认证", operation = "登出", description = "用户退出登录")
    @Log(module = "认证", type = Log.OperationType.LOGOUT)
    public void logout() {
        StpUtil.logout();
    }

    /**
     * 刷新 Token
     */
    public LoginVO refreshToken() {
        StpUtil.checkLogin();
        StpUtil.renewTimeout(86400);

        LoginVO vo = new LoginVO();
        vo.setAccessToken(StpUtil.getTokenValue());
        vo.setExpiresIn(StpUtil.getTokenTimeout());
        return vo;
    }
}
