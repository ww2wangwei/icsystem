package com.indochina.platform.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 聊天消息实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("chat_messages")
public class ChatMessage extends BaseEntity {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 消息ID（UUID）
     */
    private String messageId;
    
    /**
     * 会话ID
     */
    private String sessionId;
    
    /**
     * 消息内容
     */
    private String content;
    
    /**
     * 消息类型：text-文本, image-图片, file-文件
     */
    private String type;
    
    /**
     * 发送者类型：user-用户, service-客服
     */
    private String sender;
    
    /**
     * 发送者ID
     */
    private Long senderId;
    
    /**
     * 发送者名称
     */
    private String senderName;
    
    /**
     * 消息状态：sent-已发送, delivered-已送达, read-已读
     */
    private String status;
    
    /**
     * 文件URL（如果是文件消息）
     */
    private String fileUrl;
    
    /**
     * 文件名（如果是文件消息）
     */
    private String fileName;
    
    /**
     * 文件大小（字节）
     */
    private Long fileSize;
}