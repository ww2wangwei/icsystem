package com.indochina.platform.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.indochina.platform.entity.ChatMessage;
import com.indochina.platform.entity.ChatSession;
import com.indochina.platform.mapper.ChatMessageMapper;
import com.indochina.platform.mapper.ChatSessionMapper;
import com.indochina.platform.service.ConsultationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 在线咨询服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ConsultationServiceImpl implements ConsultationService {
    
    private final ChatSessionMapper chatSessionMapper;
    private final ChatMessageMapper chatMessageMapper;
    
    @Override
    @Transactional
    public ChatSession createSession(String userName, String userIp, String userAgent, Map<String, Object> userInfo) {
        ChatSession session = new ChatSession();
        session.setSessionId(UUID.randomUUID().toString());
        session.setUserName(userName);
        session.setUserIp(userIp);
        session.setUserAgent(userAgent);
        session.setStatus("waiting");
        
        chatSessionMapper.insert(session);
        
        log.info("创建新的咨询会话: sessionId={}, userName={}", session.getSessionId(), userName);
        return session;
    }
    
    @Override
    @Transactional
    public ChatMessage sendMessage(String sessionId, String content, String type, String sender,
                                 Long senderId, String senderName, String fileUrl, String fileName, Long fileSize) {
        ChatMessage message = new ChatMessage();
        message.setMessageId(UUID.randomUUID().toString());
        message.setSessionId(sessionId);
        message.setContent(content);
        message.setType(type);
        message.setSender(sender);
        message.setSenderId(senderId);
        message.setSenderName(senderName);
        message.setStatus("sent");
        message.setFileUrl(fileUrl);
        message.setFileName(fileName);
        message.setFileSize(fileSize);
        
        chatMessageMapper.insert(message);
        
        // 更新会话的最后消息信息
        updateSessionLastMessage(sessionId, content);
        
        log.info("发送消息: sessionId={}, sender={}, type={}", sessionId, sender, type);
        return message;
    }
    
    @Override
    public Map<String, Object> getChatHistory(String sessionId, int page, int size) {
        int offset = (page - 1) * size;
        List<ChatMessage> messages = chatMessageMapper.findBySessionId(sessionId, offset, size);
        int total = chatMessageMapper.countBySessionId(sessionId);
        
        Map<String, Object> result = new HashMap<>();
        result.put("messages", messages);
        result.put("total", total);
        result.put("hasMore", offset + messages.size() < total);
        
        return result;
    }
    
    @Override
    @Transactional
    public void endSession(String sessionId) {
        ChatSession session = chatSessionMapper.findBySessionId(sessionId);
        if (session != null) {
            session.setStatus("ended");
            chatSessionMapper.updateById(session);
            log.info("结束咨询会话: sessionId={}", sessionId);
        }
    }
    
    @Override
    public Map<String, Object> getServiceStatus() {
        // 这里可以实现真实的客服在线状态检查
        // 目前返回模拟数据
        Map<String, Object> status = new HashMap<>();
        status.put("isOnline", true);
        status.put("availableServices", 3);
        status.put("averageWaitTime", 30); // 秒
        
        return status;
    }
    
    @Override
    @Transactional
    public void assignService(String sessionId, Long serviceId) {
        ChatSession session = chatSessionMapper.findBySessionId(sessionId);
        if (session != null) {
            session.setServiceId(serviceId);
            session.setStatus("connected");
            // 这里可以查询客服信息设置客服名称
            session.setServiceName("客服" + serviceId);
            chatSessionMapper.updateById(session);
            
            log.info("分配客服: sessionId={}, serviceId={}", sessionId, serviceId);
        }
    }
    
    @Override
    @Transactional
    public void updateMessageStatus(String messageId, String status) {
        QueryWrapper<ChatMessage> wrapper = new QueryWrapper<>();
        wrapper.eq("message_id", messageId);
        ChatMessage message = chatMessageMapper.selectOne(wrapper);
        
        if (message != null) {
            message.setStatus(status);
            chatMessageMapper.updateById(message);
        }
    }
    
    @Override
    public List<ChatSession> getWaitingSessions() {
        return chatSessionMapper.findWaitingSessions();
    }
    
    @Override
    public List<ChatSession> getActiveSessionsByService(Long serviceId) {
        return chatSessionMapper.findActiveSessionsByServiceId(serviceId);
    }
    
    /**
     * 更新会话的最后消息信息
     */
    private void updateSessionLastMessage(String sessionId, String content) {
        ChatSession session = chatSessionMapper.findBySessionId(sessionId);
        if (session != null) {
            session.setLastMessage(content.length() > 100 ? content.substring(0, 100) + "..." : content);
            session.setLastMessageTime(LocalDateTime.now());
            chatSessionMapper.updateById(session);
        }
    }
}