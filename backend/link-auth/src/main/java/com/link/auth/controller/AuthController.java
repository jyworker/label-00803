package com.link.auth.controller;

import com.link.auth.dto.LoginDTO;
import com.link.auth.service.AuthService;
import com.link.auth.service.SocialAuthService;
import com.link.auth.vo.LoginVO;
import com.link.common.core.domain.R;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import me.zhyd.oauth.model.AuthCallback;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;

/**
 * 认证接口
 */
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final SocialAuthService socialAuthService;

    /**
     * 用户名密码登录
     */
    @PostMapping("/login")
    public R<LoginVO> login(@Valid @RequestBody LoginDTO dto) {
        return R.ok(authService.login(dto));
    }

    /**
     * 退出登录
     */
    @PostMapping("/logout")
    public R<Void> logout() {
        authService.logout();
        return R.ok();
    }

    /**
     * 刷新 Token
     */
    @PostMapping("/refresh")
    public R<LoginVO> refresh() {
        return R.ok(authService.refreshToken());
    }

    /**
     * 第三方登录跳转
     */
    @GetMapping("/oauth2/{type}")
    public void oauth2Redirect(@PathVariable String type, HttpServletResponse response) throws IOException {
        String authorizeUrl = socialAuthService.getAuthorizeUrl(type);
        response.sendRedirect(authorizeUrl);
    }

    /**
     * 第三方登录回调
     */
    @GetMapping("/oauth2/{type}/callback")
    public R<LoginVO> oauth2Callback(@PathVariable String type, AuthCallback callback) {
        return R.ok(socialAuthService.callback(type, callback));
    }
}
