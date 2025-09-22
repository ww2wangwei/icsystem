package com.indochina.platform.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * 图形验证码验证请求DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class GraphicVerifyRequest {
    
    /**
     * 验证码令牌
     */
    @NotBlank(message = "验证码令牌不能为空")
    private String token;
    
    /**
     * 用户输入的验证码
     */
    @NotBlank(message = "验证码不能为空")
    @Size(min = 4, max = 4, message = "验证码长度必须为4位")
    private String code;
}