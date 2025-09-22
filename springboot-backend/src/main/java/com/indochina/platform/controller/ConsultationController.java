package com.indochina.platform.controller;

import com.indochina.platform.common.R;
import com.indochina.platform.entity.ChatMessage;
import com.indochina.platform.entity.ChatSession;
import com.indochina.platform.service.ConsultationService;
import com.indochina.platform.service.FileService;
import com.indochina.platform.service.WebSocketService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 在线咨询控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/consultation")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class ConsultationController {
    
    private final ConsultationService consultationService;
    private final FileService fileService;
    private final WebSocketService webSocketService;
    
    /**
     * 创建新的咨询会话
     */
    @PostMapping("/session/create")
    public R<ChatSession> createSession(@RequestBody Map<String, Object> request, HttpServletRequest httpRequest) {
        String userName = (String) request.get("userName");
        Map<String, Object> userInfo = (Map<String, Object>) request.get("userInfo");
        
        String userIp = getClientIpAddress(httpRequest);
        String userAgent = httpRequest.getHeader("User-Agent");
        
        ChatSession session = consultationService.createSession(userName, userIp, userAgent, userInfo);
        return R.success(session);
    }
    
    /**
     * 发送消息
     */
    @PostMapping("/message/send")
    public R<ChatMessage> sendMessage(@RequestBody Map<String, Object> request) {
        // 安全地获取sessionId，支持String和Integer类型
        String sessionId = String.valueOf(request.get("sessionId"));
        String content = String.valueOf(request.get("content"));
        String type = (String) request.getOrDefault("type", "text");
        String fileUrl = request.get("fileUrl") != null ? String.valueOf(request.get("fileUrl")) : null;
        String fileName = request.get("fileName") != null ? String.valueOf(request.get("fileName")) : null;
        
        ChatMessage message = consultationService.sendMessage(
            sessionId, content, type, "user", null, "用户", fileUrl, fileName, null
        );
        
        // 触发 WebSocket 推送给客服
        try {
            webSocketService.sendToService(sessionId, content);
        } catch (Exception e) {
            log.warn("WebSocket推送失败: {}", e.getMessage());
        }
        
        return R.success(message);
    }
    
    /**
     * 获取会话消息历史
     */
    @GetMapping("/message/history")
    public R<Map<String, Object>> getChatHistory(
            @RequestParam String sessionId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "50") int size) {
        
        Map<String, Object> history = consultationService.getChatHistory(sessionId, page, size);
        return R.success(history);
    }
    
    /**
     * 结束会话
     */
    @PostMapping("/session/end")
    public R<Void> endSession(@RequestBody Map<String, String> request) {
        String sessionId = request.get("sessionId");
        consultationService.endSession(sessionId);
        return R.success(null);
    }
    
    /**
     * 获取客服在线状态
     */
    @GetMapping("/service/status")
    public R<Map<String, Object>> getServiceStatus() {
        Map<String, Object> status = consultationService.getServiceStatus();
        return R.success(status);
    }
    
    /**
     * 上传文件
     */
    @PostMapping("/file/upload")
    public R<Map<String, Object>> uploadFile(
            @RequestParam("file") MultipartFile file,
            @RequestParam("sessionId") String sessionId) {
        
        try {
            // 使用现有的文件服务上传文件
            String fileUrl = fileService.uploadFile(file, "consultation");
            
            Map<String, Object> result = new HashMap<>();
            result.put("fileUrl", fileUrl);
            result.put("fileName", file.getOriginalFilename());
            result.put("fileSize", file.getSize());
            
            return R.success(result);
        } catch (Exception e) {
            log.error("文件上传失败", e);
            return R.error("文件上传失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取等待中的会话（客服端使用）
     */
    @GetMapping("/admin/sessions/waiting")
    public R<List<ChatSession>> getWaitingSessions() {
        List<ChatSession> sessions = consultationService.getWaitingSessions();
        return R.success(sessions);
    }
    
    /**
     * 分配客服
     */
    @PostMapping("/admin/session/assign")
    public R<Void> assignService(@RequestBody Map<String, Object> request) {
        String sessionId = (String) request.get("sessionId");
        Long serviceId = Long.valueOf(request.get("serviceId").toString());
        
        consultationService.assignService(sessionId, serviceId);
        return R.success(null);
    }
    
    /**
     * 客服发送消息
     */
    @PostMapping("/admin/message/send")
    public R<ChatMessage> sendServiceMessage(@RequestBody Map<String, Object> request) {
        String sessionId = (String) request.get("sessionId");
        String content = (String) request.get("content");
        String type = (String) request.getOrDefault("type", "text");
        Long serviceId = Long.valueOf(request.get("serviceId").toString());
        String serviceName = (String) request.get("serviceName");
        
        ChatMessage message = consultationService.sendMessage(
            sessionId, content, type, "service", serviceId, serviceName, null, null, null
        );
        
        // 触发 WebSocket 推送给用户
        try {
            webSocketService.sendToUser(sessionId, content);
        } catch (Exception e) {
            log.warn("WebSocket推送失败: {}", e.getMessage());
        }
        
        return R.success(message);
    }
    
    /**
     * 获取客户端真实IP地址
     */
    private String getClientIpAddress(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty() && !"unknown".equalsIgnoreCase(xForwardedFor)) {
            return xForwardedFor.split(",")[0];
        }
        
        String xRealIp = request.getHeader("X-Real-IP");
        if (xRealIp != null && !xRealIp.isEmpty() && !"unknown".equalsIgnoreCase(xRealIp)) {
            return xRealIp;
        }
        
        return request.getRemoteAddr();
    }
}