package com.indochina.platform.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * 敏感信息访问日志实体类
 * 对应数据库表：sensitive_data_access_log
 * 
 * @author System
 * @since 2024-01-01
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sensitive_data_access_log")
public class SensitiveDataAccessLog extends BaseEntity {

    /**
     * 访问用户ID
     */
    @NotNull(message = "访问用户ID不能为空")
    private Long userId;

    /**
     * 访问用户名
     */
    @NotBlank(message = "访问用户名不能为空")
    @Size(max = 50, message = "访问用户名长度不能超过50个字符")
    private String username;

    /**
     * 用户角色
     */
    @NotBlank(message = "用户角色不能为空")
    @Size(max = 20, message = "用户角色长度不能超过20个字符")
    private String userRole;

    /**
     * 访问的数据类型
     * 枚举值：china_school(中国高校), indonesia_school(印尼高校), company(企业), student(学生)
     */
    @NotBlank(message = "数据类型不能为空")
    @Size(max = 20, message = "数据类型长度不能超过20个字符")
    private String dataType;

    /**
     * 访问的数据ID
     */
    @NotNull(message = "数据ID不能为空")
    private Long dataId;

    /**
     * 数据拥有者ID
     */
    private Long dataOwnerUserId;

    /**
     * 访问的敏感字段
     * 多个字段用逗号分隔，如：contactName,contactPhone,contactEmail
     */
    @Size(max = 200, message = "敏感字段长度不能超过200个字符")
    private String sensitiveFields;

    /**
     * 访问方式
     * 枚举值：view(查看), export(导出)
     */
    @NotBlank(message = "访问方式不能为空")
    @Size(max = 20, message = "访问方式长度不能超过20个字符")
    private String accessType;

    /**
     * 访问IP地址
     */
    @Size(max = 45, message = "IP地址长度不能超过45个字符")
    private String ipAddress;

    /**
     * 用户代理信息
     */
    @Size(max = 500, message = "用户代理信息长度不能超过500个字符")
    private String userAgent;

    /**
     * 访问结果
     * 枚举值：success(成功), denied(拒绝), error(错误)
     */
    @NotBlank(message = "访问结果不能为空")
    @Size(max = 10, message = "访问结果长度不能超过10个字符")
    private String accessResult;

    /**
     * 备注信息
     */
    @Size(max = 500, message = "备注信息长度不能超过500个字符")
    private String remark;

    // 枚举常量定义

    /**
     * 数据类型枚举
     */
    public enum DataType {
        CHINA_SCHOOL("china_school", "中国高校"),
        INDONESIA_SCHOOL("indonesia_school", "印尼高校"),
        COMPANY("company", "企业"),
        STUDENT("student", "学生");

        private final String code;
        private final String description;

        DataType(String code, String description) {
            this.code = code;
            this.description = description;
        }

        public String getCode() {
            return code;
        }

        public String getDescription() {
            return description;
        }
    }

    /**
     * 访问方式枚举
     */
    public enum AccessType {
        VIEW("view", "查看"),
        EXPORT("export", "导出");

        private final String code;
        private final String description;

        AccessType(String code, String description) {
            this.code = code;
            this.description = description;
        }

        public String getCode() {
            return code;
        }

        public String getDescription() {
            return description;
        }
    }

    /**
     * 访问结果枚举
     */
    public enum AccessResult {
        SUCCESS("success", "成功"),
        DENIED("denied", "拒绝"),
        ERROR("error", "错误");

        private final String code;
        private final String description;

        AccessResult(String code, String description) {
            this.code = code;
            this.description = description;
        }

        public String getCode() {
            return code;
        }

        public String getDescription() {
            return description;
        }
    }
}