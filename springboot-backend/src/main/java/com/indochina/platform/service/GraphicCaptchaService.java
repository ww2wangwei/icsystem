package com.indochina.platform.service;

import com.indochina.platform.dto.GraphicCaptchaResponse;
import com.indochina.platform.dto.GraphicVerifyRequest;
import com.indochina.platform.dto.GraphicVerifyResponse;

/**
 * 图形验证码服务接口
 */
public interface GraphicCaptchaService {
    
    /**
     * 生成图形验证码
     * 
     * @return 验证码响应数据
     */
    GraphicCaptchaResponse generateCaptcha();
    
    /**
     * 验证图形验证码
     * 
     * @param request 验证请求
     * @return 验证响应
     */
    GraphicVerifyResponse verifyCaptcha(GraphicVerifyRequest request);
    
    /**
     * 清理过期的验证码
     */
    void cleanExpiredCaptcha();
    
    /**
     * 检查验证令牌是否有效
     * 
     * @param verifyToken 验证令牌
     * @return 是否有效
     */
    boolean isVerifyTokenValid(String verifyToken);
    
    /**
     * 消费验证令牌（验证后删除）
     * 
     * @param verifyToken 验证令牌
     * @return 是否消费成功
     */
    boolean consumeVerifyToken(String verifyToken);
}