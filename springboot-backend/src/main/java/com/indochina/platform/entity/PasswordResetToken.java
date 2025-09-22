package com.indochina.platform.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 密码重置令牌实体类
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_password_reset_token")
public class PasswordResetToken extends BaseEntity {

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 重置令牌
     */
    private String token;

    /**
     * 过期时间
     */
    private LocalDateTime expireTime;

    /**
     * 是否已使用（0-否，1-是）
     */
    private Integer isUsed;

    /**
     * 用户邮箱（冗余字段，方便查询）
     */
    private String userEmail;
}