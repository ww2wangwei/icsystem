package com.indochina.platform.common;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 常用API返回码枚举
 */
@Schema(description = "API返回码枚举")
public enum ResultCode implements IErrorCode {
    SUCCESS(200, "操作成功"),
    FAILED(500, "操作失败"),
    VALIDATE_FAILED(400, "参数检验失败"),
    UNAUTHORIZED(401, "暂未登录或token已经过期"),
    FORBIDDEN(403, "没有相关权限"),
    NOT_FOUND(404, "请求的资源不存在"),
    
    // 用户相关错误码
    USER_NOT_FOUND(1001, "用户不存在"),
    USER_ALREADY_EXISTS(1002, "用户已存在"),
    PASSWORD_ERROR(1003, "密码错误"),
    USER_DISABLED(1004, "用户已被禁用"),
    
    // 学生相关错误码
    STUDENT_NOT_FOUND(2001, "学生信息不存在"),
    STUDENT_ALREADY_EXISTS(2002, "学生信息已存在"),
    
    // 公司相关错误码
    COMPANY_NOT_FOUND(3001, "公司信息不存在"),
    COMPANY_ALREADY_EXISTS(3002, "公司信息已存在"),
    
    // 新闻相关错误码
    NEWS_NOT_FOUND(4001, "新闻不存在"),
    NEWS_ALREADY_EXISTS(4002, "新闻已存在"),
    
    // 系统配置相关错误码
    CONFIG_NOT_FOUND(5001, "配置项不存在"),
    CONFIG_UPDATE_FAILED(5002, "配置更新失败");

    private final Integer code;
    private final String message;

    ResultCode(Integer code, String message) {
        this.code = code;
        this.message = message;
    }

    @Override
    public Integer getCode() {
        return code;
    }

    @Override
    public String getMessage() {
        return message;
    }
}