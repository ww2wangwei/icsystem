package com.indochina.platform.controller;

import com.indochina.platform.dto.GraphicCaptchaResponse;
import com.indochina.platform.dto.GraphicVerifyRequest;
import com.indochina.platform.dto.GraphicVerifyResponse;
import com.indochina.platform.service.GraphicCaptchaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

/**
 * 图形验证码控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/captcha/graphic")
@RequiredArgsConstructor
@Validated
@Tag(name = "图形验证码", description = "图形验证码相关接口")
public class GraphicCaptchaController {
    
    private final GraphicCaptchaService graphicCaptchaService;
    
    /**
     * 生成图形验证码
     */
    @GetMapping("/generate")
    @Operation(summary = "生成图形验证码", description = "生成新的图形验证码")
    public ResponseEntity<GraphicCaptchaResponse> generateCaptcha() {
        try {
            GraphicCaptchaResponse response = graphicCaptchaService.generateCaptcha();
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("生成图形验证码失败", e);
            return ResponseEntity.internalServerError().build();
        }
    }
    
    /**
     * 验证图形验证码
     */
    @PostMapping("/verify")
    @Operation(summary = "验证图形验证码", description = "验证用户输入的图形验证码")
    public ResponseEntity<GraphicVerifyResponse> verifyCaptcha(
            @Valid @RequestBody GraphicVerifyRequest request) {
        try {
            GraphicVerifyResponse response = graphicCaptchaService.verifyCaptcha(request);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("验证图形验证码失败", e);
            GraphicVerifyResponse errorResponse = GraphicVerifyResponse.failure("验证码验证异常，请重试");
            return ResponseEntity.ok(errorResponse);
        }
    }
    
    /**
     * 检查验证令牌是否有效
     */
    @GetMapping("/check-token/{verifyToken}")
    @Operation(summary = "检查验证令牌", description = "检查验证令牌是否有效")
    public ResponseEntity<Boolean> checkVerifyToken(@PathVariable String verifyToken) {
        try {
            boolean isValid = graphicCaptchaService.isVerifyTokenValid(verifyToken);
            return ResponseEntity.ok(isValid);
        } catch (Exception e) {
            log.error("检查验证令牌失败", e);
            return ResponseEntity.ok(false);
        }
    }
}