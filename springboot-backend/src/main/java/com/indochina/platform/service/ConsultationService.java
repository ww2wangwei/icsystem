package com.indochina.platform.service;

import com.indochina.platform.entity.ChatMessage;
import com.indochina.platform.entity.ChatSession;

import java.util.List;
import java.util.Map;

/**
 * 在线咨询服务接口
 */
public interface ConsultationService {
    
    /**
     * 创建新的咨询会话
     */
    ChatSession createSession(String userName, String userIp, String userAgent, Map<String, Object> userInfo);
    
    /**
     * 发送消息
     */
    ChatMessage sendMessage(String sessionId, String content, String type, String sender, 
                           Long senderId, String senderName, String fileUrl, String fileName, Long fileSize);
    
    /**
     * 获取会话消息历史
     */
    Map<String, Object> getChatHistory(String sessionId, int page, int size);
    
    /**
     * 结束会话
     */
    void endSession(String sessionId);
    
    /**
     * 获取客服在线状态
     */
    Map<String, Object> getServiceStatus();
    
    /**
     * 分配客服
     */
    void assignService(String sessionId, Long serviceId);
    
    /**
     * 更新消息状态
     */
    void updateMessageStatus(String messageId, String status);
    
    /**
     * 获取等待中的会话列表（客服端使用）
     */
    List<ChatSession> getWaitingSessions();
    
    /**
     * 获取客服的活跃会话（客服端使用）
     */
    List<ChatSession> getActiveSessionsByService(Long serviceId);
}