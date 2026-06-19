package org.lj.tails.websocket;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.*;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArraySet;

/**
 * 请假消息 WebSocket 处理器
 * 支持两种角色：
 * - teacher: 教师端，接收新请假申请通知
 * - student:{studentId}: 学生端，接收审批结果通知
 */
@Slf4j
@Component
public class LeaveWebSocketHandler implements WebSocketHandler {

    private static final CopyOnWriteArraySet<WebSocketSession> sessions = new CopyOnWriteArraySet<>();
    private static final Map<String, String> sessionRoleMap = new ConcurrentHashMap<>();

    @Autowired
    private ObjectMapper objectMapper;

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        sessions.add(session);
        log.info("WebSocket 连接建立: {}", session.getId());
    }

    @Override
    public void handleMessage(WebSocketSession session, WebSocketMessage<?> message) throws Exception {
        if (message instanceof TextMessage) {
            String payload = ((TextMessage) message).getPayload();
            log.info("收到 WebSocket 消息: {}", payload);

            try {
                Map<String, Object> data = objectMapper.readValue(payload, Map.class);
                if ("register".equals(data.get("type"))) {
                    String role = (String) data.get("role");
                    if ("teacher".equals(role)) {
                        sessionRoleMap.put(session.getId(), "teacher");
                        log.info("教师端已注册: {}", session.getId());
                    } else if ("student".equals(role) && data.get("studentId") != null) {
                        String studentKey = "student:" + data.get("studentId");
                        sessionRoleMap.put(session.getId(), studentKey);
                        log.info("学生端已注册: {}, studentId: {}", session.getId(), data.get("studentId"));
                    }
                }
            } catch (Exception e) {
                log.error("解析 WebSocket 消息失败", e);
            }
        }
    }

    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) throws Exception {
        log.error("WebSocket 传输错误: {}", session.getId(), exception);
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        sessions.remove(session);
        sessionRoleMap.remove(session.getId());
        log.info("WebSocket 连接关闭: {}, 状态: {}", session.getId(), status);
    }

    @Override
    public boolean supportsPartialMessages() {
        return false;
    }

    public void notifyTeachersNewLeave(Map<String, Object> leaveData) {
        String message = buildMessage("new_leave", leaveData);
        broadcastToRole("teacher", message);
    }

    public void notifyStudentAuditResult(Integer studentId, Map<String, Object> auditData) {
        String message = buildMessage("audit_result", auditData);
        broadcastToRole("student:" + studentId, message);
    }

    public void notifyStudentForumEvent(Integer studentId, String eventType, Map<String, Object> forumData) {
        Map<String, Object> message = new HashMap<>();
        message.put("type", eventType);
        message.put("data", forumData);
        message.put("timestamp", System.currentTimeMillis());
        broadcastToRole("student:" + studentId, toJson(message));
    }

    private String buildMessage(String type, Object data) {
        try {
            Map<String, Object> message = new ConcurrentHashMap<>();
            message.put("type", type);
            message.put("data", data);
            message.put("timestamp", System.currentTimeMillis());
            return objectMapper.writeValueAsString(message);
        } catch (Exception e) {
            log.error("构建消息失败", e);
            return "{}";
        }
    }

    private String toJson(Object data) {
        try {
            return objectMapper.writeValueAsString(data);
        } catch (Exception e) {
            log.error("序列化消息失败", e);
            return "{}";
        }
    }

    private void broadcastToRole(String role, String message) {
        for (WebSocketSession session : sessions) {
            String sessionRole = sessionRoleMap.get(session.getId());
            if (role.equals(sessionRole) && session.isOpen()) {
                try {
                    session.sendMessage(new TextMessage(message));
                    log.info("已向 {} 推送消息: {}", role, message);
                } catch (IOException e) {
                    log.error("发送消息失败: {}", session.getId(), e);
                }
            }
        }
    }
}
