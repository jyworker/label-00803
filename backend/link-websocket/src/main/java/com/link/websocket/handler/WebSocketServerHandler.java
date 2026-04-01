package com.link.websocket.handler;

import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.link.websocket.manager.ChannelManager;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.handler.codec.http.websocketx.TextWebSocketFrame;
import io.netty.handler.timeout.IdleState;
import io.netty.handler.timeout.IdleStateEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * WebSocket 消息处理器
 */
@Slf4j
@Component
@ChannelHandler.Sharable
@RequiredArgsConstructor
public class WebSocketServerHandler extends SimpleChannelInboundHandler<TextWebSocketFrame> {

    private final ChannelManager channelManager;

    @Override
    public void channelActive(ChannelHandlerContext ctx) {
        log.info("WebSocket 连接建立: {}", ctx.channel().id().asShortText());
    }

    @Override
    public void channelInactive(ChannelHandlerContext ctx) {
        channelManager.removeChannel(ctx.channel());
        log.info("WebSocket 连接断开: {}", ctx.channel().id().asShortText());
    }

    @Override
    protected void channelRead0(ChannelHandlerContext ctx, TextWebSocketFrame frame) {
        String text = frame.text();
        log.debug("收到消息: {}", text);

        try {
            JSONObject json = JSONUtil.parseObj(text);
            String type = json.getStr("type");

            switch (type) {
                case "auth" -> handleAuth(ctx, json);
                case "ping" -> handlePing(ctx);
                case "chat" -> handleChat(ctx, json);
                default -> log.warn("未知消息类型: {}", type);
            }
        } catch (Exception e) {
            log.error("消息处理异常: {}", e.getMessage());
            sendError(ctx, "消息格式错误");
        }
    }

    /**
     * 处理认证
     */
    private void handleAuth(ChannelHandlerContext ctx, JSONObject json) {
        String token = json.getStr("token");
        Long userId = json.getLong("userId");

        if (userId != null && token != null) {
            // TODO: 验证 token
            channelManager.addChannel(userId, ctx.channel());
            sendMessage(ctx, "auth_success", "认证成功");
            log.info("用户认证成功: userId={}", userId);
        } else {
            sendError(ctx, "认证失败");
        }
    }

    /**
     * 处理心跳
     */
    private void handlePing(ChannelHandlerContext ctx) {
        sendMessage(ctx, "pong", null);
    }

    /**
     * 处理聊天消息
     */
    private void handleChat(ChannelHandlerContext ctx, JSONObject json) {
        Long toUserId = json.getLong("toUserId");
        String content = json.getStr("content");

        if (toUserId != null && content != null) {
            // 发送给目标用户
            channelManager.sendToUser(toUserId, JSONUtil.createObj()
                    .set("type", "chat")
                    .set("fromUserId", channelManager.getUserId(ctx.channel()))
                    .set("content", content)
                    .toString());
        }
    }

    private void sendMessage(ChannelHandlerContext ctx, String type, Object data) {
        JSONObject response = JSONUtil.createObj()
                .set("type", type)
                .set("data", data);
        ctx.writeAndFlush(new TextWebSocketFrame(response.toString()));
    }

    private void sendError(ChannelHandlerContext ctx, String message) {
        JSONObject response = JSONUtil.createObj()
                .set("type", "error")
                .set("message", message);
        ctx.writeAndFlush(new TextWebSocketFrame(response.toString()));
    }

    @Override
    public void userEventTriggered(ChannelHandlerContext ctx, Object evt) {
        if (evt instanceof IdleStateEvent event) {
            if (event.state() == IdleState.READER_IDLE) {
                log.info("心跳超时，关闭连接: {}", ctx.channel().id().asShortText());
                ctx.close();
            }
        }
    }

    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) {
        log.error("WebSocket 异常: {}", cause.getMessage());
        ctx.close();
    }
}
