package org.lj.tails.config;

import org.lj.tails.websocket.LeaveWebSocketHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

/**
 * WebSocket 配置类
 */
@Configuration
@EnableWebSocket
public class WebSocketConfig implements WebSocketConfigurer {

    @Autowired
    private LeaveWebSocketHandler leaveWebSocketHandler;

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        // 注册请假消息 WebSocket 处理器
        registry.addHandler(leaveWebSocketHandler, "/ws/leave")
                .setAllowedOrigins("*");  // 允许所有来源跨域
    }
}
