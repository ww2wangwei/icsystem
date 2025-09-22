package com.indochina.platform.security.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 登录请求DTO
 */
@Data
public class LoginRequest {

    /**
     * 用户名
     */
    @NotBlank(message = "用户名不能为空")
    private String username;

    /**
     * 密码
     */
    @NotBlank(message = "密码不能为空")
    private String password;
    
    /**
     * 用户类型
     */
    @NotBlank(message = "用户类型不能为空")
    private String userType;
    
    /**
     * 验证码令牌（可选，用于图形验证码）
     */
    private String captchaToken;
    
    /**
     * 验证码值（可选，用于图形验证码）
     */
    private String captchaCode;
    
    /**
     * 验证令牌（滑块验证码验证成功后的令牌）
     */
    private String verifyToken;
}