package com.indochina.platform.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.indochina.platform.entity.PasswordResetToken;
import com.indochina.platform.entity.User;
import com.indochina.platform.mapper.PasswordResetTokenMapper;
import com.indochina.platform.service.EmailService;
import com.indochina.platform.service.PasswordResetService;
import com.indochina.platform.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * 密码重置服务实现类
 */
@Service
@Slf4j
public class PasswordResetServiceImpl extends ServiceImpl<PasswordResetTokenMapper, PasswordResetToken> 
        implements PasswordResetService {

    @Autowired
    private UserService userService;

    @Autowired
    private EmailService emailService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean requestPasswordReset(String usernameOrEmail) {
        try {
            // 查找用户
            User user = findUserByUsernameOrEmail(usernameOrEmail);
            if (user == null) {
                log.warn("用户不存在: {}", usernameOrEmail);
                return false;
            }

            if (!StringUtils.hasText(user.getEmail())) {
                log.warn("用户邮箱为空，无法发送重置邮件: {}", user.getUsername());
                return false;
            }

            // 生成重置令牌
            String token = generateResetToken();
            LocalDateTime expireTime = LocalDateTime.now().plusMinutes(30); // 30分钟有效期

            // 保存重置令牌
            PasswordResetToken resetToken = new PasswordResetToken();
            resetToken.setUserId(user.getId());
            resetToken.setToken(token);
            resetToken.setExpireTime(expireTime);
            resetToken.setIsUsed(0);
            resetToken.setUserEmail(user.getEmail());

            boolean saved = save(resetToken);
            if (!saved) {
                log.error("保存重置令牌失败");
                return false;
            }

            // 发送重置邮件
            boolean emailSent = emailService.sendPasswordResetEmail(user.getEmail(), user.getUsername(), token);
            if (!emailSent) {
                log.error("发送重置邮件失败");
                return false;
            }

            log.info("密码重置请求成功，用户: {}, 邮箱: {}", user.getUsername(), user.getEmail());
            return true;

        } catch (Exception e) {
            log.error("密码重置请求失败", e);
            return false;
        }
    }

    @Override
    public boolean validateResetToken(String token) {
        if (!StringUtils.hasText(token)) {
            return false;
        }

        PasswordResetToken resetToken = getTokenByValue(token);
        if (resetToken == null) {
            log.warn("重置令牌不存在: {}", token);
            return false;
        }

        // 检查是否已使用
        if (resetToken.getIsUsed() == 1) {
            log.warn("重置令牌已使用: {}", token);
            return false;
        }

        // 检查是否过期
        if (resetToken.getExpireTime().isBefore(LocalDateTime.now())) {
            log.warn("重置令牌已过期: {}", token);
            return false;
        }

        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean resetPasswordByToken(String token, String newPassword) {
        try {
            // 验证令牌
            if (!validateResetToken(token)) {
                return false;
            }

            PasswordResetToken resetToken = getTokenByValue(token);
            if (resetToken == null) {
                return false;
            }

            // 重置密码
            boolean passwordReset = userService.resetPassword(resetToken.getUserId(), newPassword);
            if (!passwordReset) {
                log.error("密码重置失败，用户ID: {}", resetToken.getUserId());
                return false;
            }

            // 标记令牌为已使用
            resetToken.setIsUsed(1);
            boolean tokenUpdated = updateById(resetToken);
            if (!tokenUpdated) {
                log.error("更新令牌状态失败");
                // 这里不返回false，因为密码已经重置成功
            }

            log.info("密码重置成功，用户ID: {}", resetToken.getUserId());
            return true;

        } catch (Exception e) {
            log.error("通过令牌重置密码失败", e);
            return false;
        }
    }

    @Override
    public void cleanupExpiredTokens() {
        try {
            LambdaQueryWrapper<PasswordResetToken> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.lt(PasswordResetToken::getExpireTime, LocalDateTime.now());
            
            int deletedCount = baseMapper.delete(queryWrapper);
            if (deletedCount > 0) {
                log.info("清理过期重置令牌数量: {}", deletedCount);
            }
        } catch (Exception e) {
            log.error("清理过期令牌失败", e);
        }
    }

    /**
     * 根据用户名或邮箱查找用户
     */
    private User findUserByUsernameOrEmail(String usernameOrEmail) {
        // 先按用户名查找
        User user = userService.getUserByUsername(usernameOrEmail);
        if (user != null) {
            return user;
        }

        // 再按邮箱查找
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getEmail, usernameOrEmail);
        return userService.getOne(queryWrapper);
    }

    /**
     * 根据令牌值获取重置令牌
     */
    private PasswordResetToken getTokenByValue(String token) {
        LambdaQueryWrapper<PasswordResetToken> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(PasswordResetToken::getToken, token);
        return getOne(queryWrapper);
    }

    /**
     * 生成重置令牌
     */
    private String generateResetToken() {
        return UUID.randomUUID().toString().replace("-", "");
    }
}