package com.indochina.platform.service.impl;

import com.indochina.platform.dto.GraphicCaptchaResponse;
import com.indochina.platform.dto.GraphicVerifyRequest;
import com.indochina.platform.dto.GraphicVerifyResponse;
import com.indochina.platform.service.GraphicCaptchaService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Base64;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * 图形验证码服务实现
 */
@Slf4j
@Service
public class GraphicCaptchaServiceImpl implements GraphicCaptchaService {
    
    private final RedisTemplate<String, Object> redisTemplate;
    
    // 验证码配置
    @Value("${captcha.graphic.width:120}")
    private int width;
    
    @Value("${captcha.graphic.height:40}")
    private int height;
    
    @Value("${captcha.graphic.length:4}")
    private int codeLength;
    
    @Value("${captcha.graphic.expire-minutes:5}")
    private int expireMinutes;
    
    @Value("${captcha.graphic.max-retry:3}")
    private int maxRetry;
    
    // Redis键前缀
    private static final String CAPTCHA_KEY_PREFIX = "graphic_captcha:";
    private static final String VERIFY_TOKEN_PREFIX = "verify_token:";
    private static final String RETRY_COUNT_PREFIX = "retry_count:";
    
    // 验证码字符集（排除容易混淆的字符）
    private static final String CHARACTERS = "23456789ABCDEFGHJKLMNPQRSTUVWXYZ";
    
    public GraphicCaptchaServiceImpl(RedisTemplate<String, Object> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }
    
    @Override
    public GraphicCaptchaResponse generateCaptcha() {
        try {
            // 生成验证码文本
            String code = generateRandomCode();
            
            // 生成令牌
            String token = UUID.randomUUID().toString().replace("-", "");
            
            // 生成验证码图片
            String imageData = generateCaptchaImage(code);
            
            // 存储到Redis
            String cacheKey = CAPTCHA_KEY_PREFIX + token;
            redisTemplate.opsForValue().set(cacheKey, code, expireMinutes, TimeUnit.MINUTES);
            
            // 初始化重试次数
            String retryKey = RETRY_COUNT_PREFIX + token;
            redisTemplate.opsForValue().set(retryKey, maxRetry, expireMinutes, TimeUnit.MINUTES);
            
            long expireTime = System.currentTimeMillis() + expireMinutes * 60 * 1000;
            
            log.info("生成图形验证码成功，token: {}, code: {}", token, code);
            
            return GraphicCaptchaResponse.builder()
                    .token(token)
                    .imageData(imageData)
                    .expireTime(expireTime)
                    .width(width)
                    .height(height)
                    .build();
                    
        } catch (Exception e) {
            log.error("生成图形验证码失败", e);
            throw new RuntimeException("生成验证码失败", e);
        }
    }
    
    @Override
    public GraphicVerifyResponse verifyCaptcha(GraphicVerifyRequest request) {
        String token = request.getToken();
        String inputCode = request.getCode().toUpperCase();
        
        try {
            // 检查验证码是否存在
            String cacheKey = CAPTCHA_KEY_PREFIX + token;
            String correctCode = (String) redisTemplate.opsForValue().get(cacheKey);
            
            if (correctCode == null) {
                log.warn("验证码已过期或不存在，token: {}", token);
                return GraphicVerifyResponse.failure("验证码已过期，请重新获取");
            }
            
            // 检查重试次数
            String retryKey = RETRY_COUNT_PREFIX + token;
            Integer remainingRetries = (Integer) redisTemplate.opsForValue().get(retryKey);
            
            if (remainingRetries == null || remainingRetries <= 0) {
                // 清理相关缓存
                redisTemplate.delete(cacheKey);
                redisTemplate.delete(retryKey);
                log.warn("验证码重试次数已用完，token: {}", token);
                return GraphicVerifyResponse.failure("验证次数已用完，请重新获取验证码");
            }
            
            // 验证码校验
            if (correctCode.equals(inputCode)) {
                // 验证成功，清理验证码缓存
                redisTemplate.delete(cacheKey);
                redisTemplate.delete(retryKey);
                
                // 生成验证令牌
                String verifyToken = UUID.randomUUID().toString().replace("-", "");
                String verifyKey = VERIFY_TOKEN_PREFIX + verifyToken;
                redisTemplate.opsForValue().set(verifyKey, "valid", 10, TimeUnit.MINUTES);
                
                log.info("图形验证码验证成功，token: {}, verifyToken: {}", token, verifyToken);
                return GraphicVerifyResponse.success(verifyToken);
                
            } else {
                // 验证失败，减少重试次数
                remainingRetries--;
                redisTemplate.opsForValue().set(retryKey, remainingRetries, expireMinutes, TimeUnit.MINUTES);
                
                log.warn("图形验证码验证失败，token: {}, 输入: {}, 正确: {}, 剩余重试: {}", 
                        token, inputCode, correctCode, remainingRetries);
                
                if (remainingRetries <= 0) {
                    // 重试次数用完，清理缓存
                    redisTemplate.delete(cacheKey);
                    redisTemplate.delete(retryKey);
                    return GraphicVerifyResponse.failure("验证失败次数过多，请重新获取验证码");
                } else {
                    return GraphicVerifyResponse.failure(
                            String.format("验证码错误，还可重试%d次", remainingRetries), 
                            remainingRetries
                    );
                }
            }
            
        } catch (Exception e) {
            log.error("验证图形验证码异常，token: {}", token, e);
            return GraphicVerifyResponse.failure("验证码验证异常，请重试");
        }
    }
    
    @Override
    public void cleanExpiredCaptcha() {
        // Redis的TTL机制会自动清理过期数据，这里可以添加额外的清理逻辑
        log.debug("执行过期验证码清理任务");
    }
    
    @Override
    public boolean isVerifyTokenValid(String verifyToken) {
        if (verifyToken == null || verifyToken.trim().isEmpty()) {
            return false;
        }
        
        String verifyKey = VERIFY_TOKEN_PREFIX + verifyToken;
        return redisTemplate.hasKey(verifyKey);
    }
    
    @Override
    public boolean consumeVerifyToken(String verifyToken) {
        if (verifyToken == null || verifyToken.trim().isEmpty()) {
            return false;
        }
        
        String verifyKey = VERIFY_TOKEN_PREFIX + verifyToken;
        Boolean deleted = redisTemplate.delete(verifyKey);
        
        log.info("消费验证令牌: {}, 结果: {}", verifyToken, deleted);
        return Boolean.TRUE.equals(deleted);
    }
    
    /**
     * 生成随机验证码
     */
    private String generateRandomCode() {
        Random random = new Random();
        StringBuilder code = new StringBuilder();
        
        for (int i = 0; i < codeLength; i++) {
            code.append(CHARACTERS.charAt(random.nextInt(CHARACTERS.length())));
        }
        
        return code.toString();
    }
    
    /**
     * 生成验证码图片
     */
    private String generateCaptchaImage(String code) throws IOException {
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2d = image.createGraphics();
        
        // 设置抗锯齿
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        // 填充背景
        g2d.setColor(Color.WHITE);
        g2d.fillRect(0, 0, width, height);
        
        // 绘制干扰线
        Random random = new Random();
        g2d.setStroke(new BasicStroke(1.5f));
        for (int i = 0; i < 8; i++) {
            g2d.setColor(new Color(random.nextInt(150), random.nextInt(150), random.nextInt(150)));
            int x1 = random.nextInt(width);
            int y1 = random.nextInt(height);
            int x2 = random.nextInt(width);
            int y2 = random.nextInt(height);
            g2d.drawLine(x1, y1, x2, y2);
        }
        
        // 绘制验证码字符
        Font font = new Font("Arial", Font.BOLD, 24);
        g2d.setFont(font);
        
        int charWidth = width / codeLength;
        for (int i = 0; i < code.length(); i++) {
            // 随机颜色
            g2d.setColor(new Color(random.nextInt(100), random.nextInt(100), random.nextInt(100)));
            
            // 随机位置和角度
            int x = i * charWidth + random.nextInt(charWidth / 3) + 5;
            int y = height / 2 + random.nextInt(10) - 5 + 8;
            
            // 随机旋转
            double angle = (random.nextDouble() - 0.5) * 0.4;
            g2d.rotate(angle, x, y);
            
            g2d.drawString(String.valueOf(code.charAt(i)), x, y);
            
            // 恢复旋转
            g2d.rotate(-angle, x, y);
        }
        
        // 添加噪点
        for (int i = 0; i < 50; i++) {
            g2d.setColor(new Color(random.nextInt(200), random.nextInt(200), random.nextInt(200)));
            int x = random.nextInt(width);
            int y = random.nextInt(height);
            g2d.fillOval(x, y, 1, 1);
        }
        
        g2d.dispose();
        
        // 转换为Base64
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ImageIO.write(image, "PNG", baos);
        byte[] imageBytes = baos.toByteArray();
        
        return "data:image/png;base64," + Base64.getEncoder().encodeToString(imageBytes);
    }
}