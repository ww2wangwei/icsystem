package com.indochina.platform.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 图形验证码验证响应DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GraphicVerifyResponse {
    
    /**
     * 验证是否成功
     */
    private Boolean success;
    
    /**
     * 响应消息
     */
    private String message;
    
    /**
     * 验证成功后的令牌（用于登录）
     */
    private String verifyToken;
    
    /**
     * 剩余重试次数
     */
    private Integer remainingRetries;
    
    /**
     * 创建成功响应
     */
    public static GraphicVerifyResponse success(String verifyToken) {
        return GraphicVerifyResponse.builder()
                .success(true)
                .message("验证成功")
                .verifyToken(verifyToken)
                .build();
    }
    
    /**
     * 创建失败响应
     */
    public static GraphicVerifyResponse failure(String message) {
        return GraphicVerifyResponse.builder()
                .success(false)
                .message(message)
                .build();
    }
    
    /**
     * 创建失败响应（带重试次数）
     */
    public static GraphicVerifyResponse failure(String message, Integer remainingRetries) {
        return GraphicVerifyResponse.builder()
                .success(false)
                .message(message)
                .remainingRetries(remainingRetries)
                .build();
    }
}