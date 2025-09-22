package com.indochina.platform.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

/**
 * WebSocket消息服务
 */
@Slf4j
@Service
public class WebSocketService {

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    /**
     * 向指定会话发送消息
     * 
     * @param sessionId 会话ID
     * @param message 消息内容
     */
    public void sendToSession(String sessionId, String message) {
        try {
            messagingTemplate.convertAndSend("/topic/consultation/" + sessionId, message);
            log.info("WebSocket消息发送成功，sessionId: {}", sessionId);
        } catch (Exception e) {
            log.error("WebSocket消息发送失败，sessionId: {}", sessionId, e);
        }
    }

    /**
     * 向用户发送消息
     * 
     * @param sessionId 会话ID
     * @param messageContent 消息内容
     */
    public void sendToUser(String sessionId, String messageContent) {
        String message = createMessage("service_reply", messageContent, System.currentTimeMillis());
        sendToSession(sessionId, message);
    }

    /**
     * 向客服发送消息
     * 
     * @param sessionId 会话ID
     * @param messageContent 消息内容
     */
    public void sendToService(String sessionId, String messageContent) {
        String message = createMessage("user_message", messageContent, System.currentTimeMillis());
        sendToSession(sessionId, message);
    }

    /**
     * 发送系统通知
     * 
     * @param sessionId 会话ID
     * @param notification 通知内容
     */
    public void sendNotification(String sessionId, String notification) {
        String message = createMessage("notification", notification, System.currentTimeMillis());
        sendToSession(sessionId, message);
    }

    /**
     * 获取当前连接数
     * 
     * @return 连接数
     */
    public int getConnectionCount() {
        // STOMP协议下连接数统计需要通过其他方式实现
        // 这里暂时返回0，后续可以通过SessionRegistry等方式实现
        return 0;
    }

    /**
     * 创建消息JSON字符串
     * 
     * @param type 消息类型
     * @param data 消息数据
     * @param timestamp 时间戳
     * @return JSON字符串
     */
    private String createMessage(String type, Object data, long timestamp) {
        return String.format(
            "{\"type\":\"%s\",\"data\":\"%s\",\"timestamp\":%d}",
            type, data.toString().replace("\"", "\\\""), timestamp
        );
    }
}