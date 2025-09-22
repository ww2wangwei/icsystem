package com.indochina.platform.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.indochina.platform.enums.UserType;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 权限配置表实体类
 * 用于存储各用户类型对各资源的权限配置
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_permission_config")
public class PermissionConfig extends BaseEntity {

    /**
     * 用户类型
     */
    private UserType userType;

    /**
     * 资源类型
     * 如: news, china_school, indonesia_school, company, student, alliance, system
     */
    private String resourceType;

    /**
     * 权限配置JSON
     * 格式: {"read":true,"write":true,"delete":true,"manage":false}
     */
    private String permissions;

    /**
     * 权限描述
     */
    private String description;

    /**
     * 是否启用 (0-禁用, 1-启用)
     */
    private Integer isActive;
}