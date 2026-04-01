package com.link.auth.config;

import lombok.Data;
import me.zhyd.oauth.config.AuthConfig;
import me.zhyd.oauth.request.*;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.Map;

/**
 * 第三方登录配置
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "social")
public class SocialAuthConfig {

    private Map<String, AuthConfig> providers;

    /**
     * 获取 AuthRequest
     */
    public AuthRequest getAuthRequest(String type) {
        if (providers == null || !providers.containsKey(type)) {
            return null;
        }

        AuthConfig config = providers.get(type);
        return switch (type.toLowerCase()) {
            case "github" -> new AuthGithubRequest(config);
            case "gitee" -> new AuthGiteeRequest(config);
            case "wechat_open" -> new AuthWeChatOpenRequest(config);
            case "dingtalk" -> new AuthDingTalkRequest(config);
            case "alipay" -> new AuthAlipayRequest(config);
            case "qq" -> new AuthQqRequest(config);
            case "weibo" -> new AuthWeiboRequest(config);
            default -> null;
        };
    }
}
