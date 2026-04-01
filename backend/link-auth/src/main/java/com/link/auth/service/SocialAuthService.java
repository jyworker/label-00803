package com.link.auth.service;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.util.IdUtil;
import com.link.auth.config.SocialAuthConfig;
import com.link.auth.entity.SysUser;
import com.link.auth.entity.SysUserSocial;
import com.link.auth.mapper.AuthUserMapper;
import com.link.auth.mapper.SysUserSocialMapper;
import com.link.auth.vo.LoginVO;
import com.link.common.exception.ServiceException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import me.zhyd.oauth.model.AuthCallback;
import me.zhyd.oauth.model.AuthResponse;
import me.zhyd.oauth.model.AuthUser;
import me.zhyd.oauth.request.AuthRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * 第三方登录服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SocialAuthService {

    private final SocialAuthConfig socialAuthConfig;
    private final AuthUserMapper userMapper;
    private final SysUserSocialMapper userSocialMapper;

    /**
     * 获取授权跳转URL
     */
    public String getAuthorizeUrl(String type) {
        AuthRequest authRequest = socialAuthConfig.getAuthRequest(type);
        if (authRequest == null) {
            throw new ServiceException("不支持的登录方式: " + type);
        }
        return authRequest.authorize(IdUtil.fastSimpleUUID());
    }

    /**
     * 第三方登录回调
     */
    @Transactional(rollbackFor = Exception.class)
    public LoginVO callback(String type, AuthCallback callback) {
        AuthRequest authRequest = socialAuthConfig.getAuthRequest(type);
        if (authRequest == null) {
            throw new ServiceException("不支持的登录方式: " + type);
        }

        AuthResponse<AuthUser> response = authRequest.login(callback);
        if (!response.ok()) {
            log.error("第三方登录失败: {}", response.getMsg());
            throw new ServiceException("第三方登录失败: " + response.getMsg());
        }

        AuthUser authUser = response.getData();
        String socialId = authUser.getUuid();

        // 查找是否已绑定
        SysUserSocial userSocial = userSocialMapper.selectBySocial(type, socialId);
        Long userId;

        if (userSocial != null) {
            // 已绑定，直接登录
            userId = userSocial.getUserId();
        } else {
            // 未绑定，创建新用户并绑定
            SysUser newUser = new SysUser();
            newUser.setUsername(type + "_" + socialId);
            newUser.setPassword(""); // 第三方登录无密码
            newUser.setNickname(authUser.getNickname());
            newUser.setAvatar(authUser.getAvatar());
            newUser.setStatus(1);
            newUser.setCreateTime(LocalDateTime.now());
            userMapper.insert(newUser);
            userId = newUser.getId();

            // 保存绑定关系
            SysUserSocial social = new SysUserSocial();
            social.setUserId(userId);
            social.setSocialType(type);
            social.setSocialId(socialId);
            social.setSocialUsername(authUser.getUsername());
            social.setSocialAvatar(authUser.getAvatar());
            social.setCreateTime(LocalDateTime.now());
            userSocialMapper.insert(social);

            log.info("第三方登录创建新用户: type={}, socialId={}", type, socialId);
        }

        // 登录
        StpUtil.login(userId);

        LoginVO vo = new LoginVO();
        vo.setAccessToken(StpUtil.getTokenValue());
        vo.setExpiresIn(StpUtil.getTokenTimeout());

        log.info("第三方登录成功: type={}, userId={}", type, userId);
        return vo;
    }
}
