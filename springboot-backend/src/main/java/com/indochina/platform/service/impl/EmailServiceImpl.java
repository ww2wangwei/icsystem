package com.indochina.platform.service.impl;

import com.indochina.platform.service.EmailService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 邮件发送服务实现类
 * 注意：这是一个模拟实现，生产环境需要配置真实的邮件服务
 */
@Service
@Slf4j
public class EmailServiceImpl implements EmailService {

    @Override
    public boolean sendSimpleEmail(String to, String subject, String content) {
        try {
            // 模拟邮件发送
            log.info("模拟发送简单邮件:");
            log.info("收件人: {}", to);
            log.info("主题: {}", subject);
            log.info("内容: {}", content);
            
            // 生产环境需要集成真实的邮件服务
            // 例如使用Spring Boot的JavaMailSender
            
            return true;
        } catch (Exception e) {
            log.error("邮件发送失败", e);
            return false;
        }
    }

    @Override
    public boolean sendHtmlEmail(String to, String subject, String htmlContent) {
        try {
            // 模拟HTML邮件发送
            log.info("模拟发送HTML邮件:");
            log.info("收件人: {}", to);
            log.info("主题: {}", subject);
            log.info("HTML内容: {}", htmlContent);
            
            // 生产环境需要集成真实的邮件服务
            
            return true;
        } catch (Exception e) {
            log.error("HTML邮件发送失败", e);
            return false;
        }
    }

    @Override
    public boolean sendPasswordResetEmail(String to, String username, String resetToken) {
        String subject = "【中印尼产教融合平台】密码重置";
        String htmlContent = buildPasswordResetEmailContent(username, resetToken);
        
        return sendHtmlEmail(to, subject, htmlContent);
    }

    @Override
    public boolean sendVerifyCodeEmail(String to, String verifyCode) {
        String subject = "【中印尼产教融合平台】验证码";
        String content = String.format("您的验证码是：%s，有效期为10分钟，请勿泄露给他人。", verifyCode);
        
        return sendSimpleEmail(to, subject, content);
    }

    /**
     * 构建密码重置邮件内容
     */
    private String buildPasswordResetEmailContent(String username, String resetToken) {
        return String.format("""
            <html>
            <body>
                <h2>密码重置通知</h2>
                <p>尊敬的用户 %s：</p>
                <p>您申请了密码重置，请点击下面的链接重置您的密码：</p>
                <p><a href="http://localhost:5173/reset-password?token=%s">重置密码</a></p>
                <p>或者复制以下链接到浏览器中打开：</p>
                <p>http://localhost:5173/reset-password?token=%s</p>
                <p><strong>注意：</strong></p>
                <ul>
                    <li>此链接有效期为30分钟</li>
                    <li>为了您的账户安全，请勿将此链接分享给他人</li>
                    <li>如果您没有申请密码重置，请忽略此邮件</li>
                </ul>
                <p>中印尼国际产教融合信息平台</p>
            </body>
            </html>
            """, username, resetToken, resetToken);
    }
}