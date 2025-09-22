package com.indochina.platform.service;

/**
 * 邮件发送服务接口
 */
public interface EmailService {

    /**
     * 发送简单文本邮件
     * @param to 收件人邮箱
     * @param subject 主题
     * @param content 内容
     * @return 是否发送成功
     */
    boolean sendSimpleEmail(String to, String subject, String content);

    /**
     * 发送HTML邮件
     * @param to 收件人邮箱
     * @param subject 主题
     * @param htmlContent HTML内容
     * @return 是否发送成功
     */
    boolean sendHtmlEmail(String to, String subject, String htmlContent);

    /**
     * 发送密码重置邮件
     * @param to 收件人邮箱
     * @param username 用户名
     * @param resetToken 重置令牌
     * @return 是否发送成功
     */
    boolean sendPasswordResetEmail(String to, String username, String resetToken);

    /**
     * 发送验证码邮件
     * @param to 收件人邮箱
     * @param verifyCode 验证码
     * @return 是否发送成功
     */
    boolean sendVerifyCodeEmail(String to, String verifyCode);
}