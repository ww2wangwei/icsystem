package com.indochina.platform.controller;

import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.beans.factory.annotation.Autowired;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Map;
import java.util.HashMap;

/**
 * WebSocket控制器
 * 处理在线咨询的实时消息
 */
@Controller
public class WebSocketController {

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 处理客户端发送的消息
     * @param sessionId 会话ID
     * @param message 消息内容
     * @return 处理后的消息
     */
    @MessageMapping("/consultation/{sessionId}/send")
    @SendTo("/topic/consultation/{sessionId}")
    public Map<String, Object> handleMessage(@DestinationVariable String sessionId, Map<String, Object> message) {
        try {
            // 处理收到的消息
            
            // 创建响应消息
            Map<String, Object> response = new HashMap<>();
            response.put("sessionId", sessionId);
            response.put("type", "message");
            response.put("content", message.get("content"));
            response.put("sender", message.get("sender"));
            response.put("timestamp", System.currentTimeMillis());
            
            return response;
        } catch (Exception e) {
            System.err.println("处理WebSocket消息时出错: " + e.getMessage());
            e.printStackTrace();
            
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("type", "error");
            errorResponse.put("message", "消息处理失败");
            return errorResponse;
        }
    }

    /**
     * 发送系统消息到指定会话
     * @param sessionId 会话ID
     * @param message 消息内容
     */
    public void sendSystemMessage(String sessionId, String message) {
        Map<String, Object> systemMessage = new HashMap<>();
        systemMessage.put("type", "system");
        systemMessage.put("content", message);
        systemMessage.put("timestamp", System.currentTimeMillis());
        
        messagingTemplate.convertAndSend("/topic/consultation/" + sessionId, systemMessage);
    }

    /**
     * 处理用户连接事件
     * @param sessionId 会话ID
     */
    @MessageMapping("/consultation/{sessionId}/connect")
    public void handleConnect(@DestinationVariable String sessionId) {
        // 用户连接到会话
        sendSystemMessage(sessionId, "欢迎来到在线咨询，客服将很快为您服务");
    }

    /**
     * 处理用户断开连接事件
     * @param sessionId 会话ID
     */
    @MessageMapping("/consultation/{sessionId}/disconnect")
    public void handleDisconnect(@DestinationVariable String sessionId) {
        // 用户断开会话
    }
}