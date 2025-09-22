package com.indochina.platform.security.dto;

import lombok.Data;

/**
 * 登录响应DTO
 */
@Data
public class LoginResponse {

    /**
     * JWT令牌
     */
    private String token;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 用户名
     */
    private String username;

    /**
     * 昵称
     */
    private String nickname;

    /**
     * 头像
     */
    private String avatar;

    /**
     * 用户类型（0-管理员，1-中国高校，2-印尼高校，3-中资企业，4-留学生）
     */
    private Integer userType;

    /**
     * 是否是超级管理员（0-否，1-是）
     */
    private Integer isAdmin;

    /**
     * 用户状态（0-待审核，1-已审核）
     */
    private Integer status;
}