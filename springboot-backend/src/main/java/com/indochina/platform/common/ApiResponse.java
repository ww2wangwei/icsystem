package com.indochina.platform.common;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.io.Serializable;

/**
 * API响应结果封装类
 * 统一API响应格式
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "API响应结果封装")
public class ApiResponse<T> implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 状态码
     */
    @Schema(description = "状态码", example = "200")
    private Integer code;

    /**
     * 返回消息
     */
    @Schema(description = "返回消息", example = "操作成功")
    private String message;

    /**
     * 返回数据
     */
    @Schema(description = "返回数据")
    private T data;

    /**
     * 成功返回结果
     *
     * @param data 返回数据
     * @return API响应结果
     */
    public static <T> ApiResponse<T> success(T data) {
        return new ApiResponse<>(ResultCode.SUCCESS.getCode(), ResultCode.SUCCESS.getMessage(), data);
    }

    /**
     * 成功返回结果
     *
     * @param data    返回数据
     * @param message 返回消息
     * @return API响应结果
     */
    public static <T> ApiResponse<T> success(T data, String message) {
        return new ApiResponse<>(ResultCode.SUCCESS.getCode(), message, data);
    }

    /**
     * 成功返回结果（无数据）
     *
     * @param message 返回消息
     * @return API响应结果
     */
    public static <T> ApiResponse<T> success(String message) {
        return new ApiResponse<>(ResultCode.SUCCESS.getCode(), message, null);
    }

    /**
     * 失败返回结果
     *
     * @param errorCode 错误码
     * @return API响应结果
     */
    public static <T> ApiResponse<T> error(IErrorCode errorCode) {
        return new ApiResponse<>(errorCode.getCode(), errorCode.getMessage(), null);
    }

    /**
     * 失败返回结果
     *
     * @param errorCode 错误码
     * @param message   错误消息
     * @return API响应结果
     */
    public static <T> ApiResponse<T> error(IErrorCode errorCode, String message) {
        return new ApiResponse<>(errorCode.getCode(), message, null);
    }

    /**
     * 失败返回结果
     *
     * @param message 错误消息
     * @return API响应结果
     */
    public static <T> ApiResponse<T> error(String message) {
        return new ApiResponse<>(ResultCode.FAILED.getCode(), message, null);
    }

    /**
     * 失败返回结果
     *
     * @return API响应结果
     */
    public static <T> ApiResponse<T> error() {
        return error(ResultCode.FAILED);
    }

    /**
     * 参数验证失败返回结果
     *
     * @return API响应结果
     */
    public static <T> ApiResponse<T> validateFailed() {
        return error(ResultCode.VALIDATE_FAILED);
    }

    /**
     * 参数验证失败返回结果
     *
     * @param message 错误消息
     * @return API响应结果
     */
    public static <T> ApiResponse<T> validateFailed(String message) {
        return new ApiResponse<>(ResultCode.VALIDATE_FAILED.getCode(), message, null);
    }

    /**
     * 未登录返回结果
     *
     * @return API响应结果
     */
    public static <T> ApiResponse<T> unauthorized() {
        return error(ResultCode.UNAUTHORIZED);
    }

    /**
     * 未授权返回结果
     *
     * @return API响应结果
     */
    public static <T> ApiResponse<T> forbidden() {
        return error(ResultCode.FORBIDDEN);
    }

    /**
     * 判断是否成功
     *
     * @return 是否成功
     */
    public boolean isSuccess() {
        return ResultCode.SUCCESS.getCode().equals(this.code);
    }

    /**
     * 判断是否失败
     *
     * @return 是否失败
     */
    public boolean isError() {
        return !isSuccess();
    }
}