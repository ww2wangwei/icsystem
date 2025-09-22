package com.indochina.platform.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 客服会话实体
 */
@Data
@TableName("chat_sessions")
public class ChatSession {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 会话ID（UUID）
     */
    private String sessionId;
    
    /**
     * 用户ID（可选，游客为空）
     */
    private Long userId;
    
    /**
     * 用户名称
     */
    private String userName;
    
    /**
     * 用户头像
     */
    private String userAvatar;
    
    /**
     * 会话状态：waiting-等待中, connected-已连接, ended-已结束
     */
    private String status;
    
    /**
     * 分配的客服ID
     */
    private Long serviceId;
    
    /**
     * 客服名称
     */
    private String serviceName;
    
    /**
     * 最后一条消息
     */
    private String lastMessage;
    
    /**
     * 最后消息时间
     */
    private java.time.LocalDateTime lastMessageTime;
    
    /**
     * 用户IP地址
     */
    private String userIp;
    
    /**
     * 用户浏览器信息
     */
    private String userAgent;
    
    /**
     * 创建时间
     */
    @TableField(value = "created_at", fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
    
    /**
     * 更新时间
     */
    @TableField(value = "updated_at", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}