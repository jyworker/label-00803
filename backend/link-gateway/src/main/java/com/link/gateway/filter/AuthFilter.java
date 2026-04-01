package com.link.gateway.filter;

import cn.dev33.satoken.reactor.filter.SaReactorFilter;
import cn.dev33.satoken.router.SaRouter;
import cn.dev33.satoken.stp.StpUtil;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 网关认证过滤器
 */
@Configuration
public class AuthFilter {

    @Bean
    public SaReactorFilter getSaReactorFilter() {
        return new SaReactorFilter()
                // 拦截所有路由
                .addInclude("/**")
                // 放行路由
                .addExclude("/auth/**", "/doc.html", "/webjars/**", "/swagger-resources/**", "/v3/api-docs/**")
                // 认证函数
                .setAuth(obj -> {
                    SaRouter.match("/**", r -> StpUtil.checkLogin());
                })
                // 异常处理
                .setError(e -> {
                    return "{\"code\":401,\"msg\":\"" + e.getMessage() + "\"}";
                });
    }
}
