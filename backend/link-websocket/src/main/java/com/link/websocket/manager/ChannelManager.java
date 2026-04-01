package com.link.websocket.manager;

import io.netty.channel.Channel;
import io.netty.handler.codec.http.websocketx.TextWebSocketFrame;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Channel 管理器
 */
@Slf4j
@Component
public class ChannelManager {

    /**
     * 用户ID -> Channel
     */
    private final Map<Long, Channel> userChannelMap = new ConcurrentHashMap<>();

    /**
     * Channel ID -> 用户ID
     */
    private final Map<String, Long> channelUserMap = new ConcurrentHashMap<>();

    /**
     * 添加 Channel
     */
    public void addChannel(Long userId, Channel channel) {
        // 移除旧连接
        Channel oldChannel = userChannelMap.get(userId);
        if (oldChannel != null && oldChannel.isActive()) {
            oldChannel.close();
        }

        userChannelMap.put(userId, channel);
        channelUserMap.put(channel.id().asShortText(), userId);
        log.info("用户上线: userId={}, 当前在线: {}", userId, userChannelMap.size());
    }

    /**
     * 移除 Channel
     */
    public void removeChannel(Channel channel) {
        String channelId = channel.id().asShortText();
        Long userId = channelUserMap.remove(channelId);
        if (userId != null) {
            userChannelMap.remove(userId);
            log.info("用户下线: userId={}, 当前在线: {}", userId, userChannelMap.size());
        }
    }

    /**
     * 获取用户ID
     */
    public Long getUserId(Channel channel) {
        return channelUserMap.get(channel.id().asShortText());
    }

    /**
     * 发送消息给指定用户
     */
    public void sendToUser(Long userId, String message) {
        Channel channel = userChannelMap.get(userId);
        if (channel != null && channel.isActive()) {
            channel.writeAndFlush(new TextWebSocketFrame(message));
        }
    }

    /**
     * 广播消息给所有用户
     */
    public void broadcast(String message) {
        userChannelMap.values().forEach(channel -> {
            if (channel.isActive()) {
                channel.writeAndFlush(new TextWebSocketFrame(message));
            }
        });
    }

    /**
     * 获取在线用户数
     */
    public int getOnlineCount() {
        return userChannelMap.size();
    }

    /**
     * 判断用户是否在线
     */
    public boolean isOnline(Long userId) {
        Channel channel = userChannelMap.get(userId);
        return channel != null && channel.isActive();
    }
}
