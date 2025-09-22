package com.indochina.platform.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 图形验证码响应DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GraphicCaptchaResponse {
    
    /**
     * 验证码令牌
     */
    private String token;
    
    /**
     * Base64编码的验证码图片
     */
    private String imageData;
    
    /**
     * 过期时间戳
     */
    private Long expireTime;
    
    /**
     * 图片宽度
     */
    private Integer width;
    
    /**
     * 图片高度
     */
    private Integer height;
}