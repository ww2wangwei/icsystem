package com.indochina.platform.service;

/**
 * 密码重置服务接口
 */
public interface PasswordResetService {

    /**
     * 发起密码重置请求
     * @param usernameOrEmail 用户名或邮箱
     * @return 是否发起成功
     */
    boolean requestPasswordReset(String usernameOrEmail);

    /**
     * 验证重置令牌
     * @param token 重置令牌
     * @return 是否有效
     */
    boolean validateResetToken(String token);

    /**
     * 通过令牌重置密码
     * @param token 重置令牌
     * @param newPassword 新密码
     * @return 是否重置成功
     */
    boolean resetPasswordByToken(String token, String newPassword);

    /**
     * 清理过期的重置令牌
     */
    void cleanupExpiredTokens();
}