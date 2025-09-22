package com.indochina.platform.common;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 错误码接口
 */
@Schema(description = "错误码接口")
public interface IErrorCode {
    /**
     * 获取错误码
     * @return 错误码
     */
    @Schema(description = "错误码")
    Integer getCode();

    /**
     * 获取错误信息
     * @return 错误信息
     */
    @Schema(description = "错误信息")
    String getMessage();
}