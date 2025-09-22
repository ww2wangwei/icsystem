package com.indochina.platform.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

/**
 * 权限实体类
 * 对应数据库表：sys_permission
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_permission")
@Schema(description = "权限实体")
public class Permission extends BaseEntity {

    /**
     * 权限名称
     */
    @NotBlank(message = "权限名称不能为空")
    @Size(max = 100, message = "权限名称长度不能超过100个字符")
    @Schema(description = "权限名称", example = "用户管理")
    private String permissionName;

    /**
     * 权限编码
     */
    @NotBlank(message = "权限编码不能为空")
    @Size(max = 100, message = "权限编码长度不能超过100个字符")
    @Schema(description = "权限编码", example = "system:user:list")
    private String permissionCode;

    /**
     * 权限类型（1-菜单，2-按钮）
     */
    @NotNull(message = "权限类型不能为空")
    @Schema(description = "权限类型", example = "1")
    private Integer permissionType;

    /**
     * 父级权限ID
     */
    @Schema(description = "父级权限ID", example = "1")
    private Long parentId;

    /**
     * 菜单URL
     */
    @Size(max = 200, message = "菜单URL长度不能超过200个字符")
    @Schema(description = "菜单URL", example = "/system/user")
    private String menuUrl;

    /**
     * 菜单图标
     */
    @Size(max = 50, message = "菜单图标长度不能超过50个字符")
    @Schema(description = "菜单图标", example = "user")
    private String menuIcon;

    /**
     * API接口地址
     */
    @Size(max = 200, message = "API接口地址长度不能超过200个字符")
    @Schema(description = "API接口地址", example = "/api/users")
    private String apiUrl;

    /**
     * HTTP请求方法
     */
    @Size(max = 10, message = "HTTP请求方法长度不能超过10个字符")
    @Schema(description = "HTTP请求方法", example = "GET")
    private String httpMethod;

    /**
     * 组件路径
     */
    @Size(max = 200, message = "组件路径长度不能超过200个字符")
    @Schema(description = "组件路径", example = "system/user/index")
    private String componentPath;

    /**
     * 状态（0-禁用，1-启用）
     */
    @Schema(description = "状态", example = "1")
    private Integer status;

    /**
     * 排序号
     */
    @Schema(description = "排序号", example = "1")
    private Integer sortOrder;

    /**
     * 权限层级
     */
    @Schema(description = "权限层级", example = "1")
    private Integer level;

    /**
     * 是否外部链接（0-否，1-是）
     */
    @Schema(description = "是否外部链接", example = "0")
    private Integer isExternal;

    /**
     * 是否缓存（0-否，1-是）
     */
    @Schema(description = "是否缓存", example = "1")
    private Integer isCache;

    /**
     * 是否可见（0-隐藏，1-显示）
     */
    @Schema(description = "是否可见", example = "1")
    private Integer isVisible;

    /**
     * 子权限列表（非数据库字段）
     */
    @TableField(exist = false)
    @Schema(description = "子权限列表")
    private List<Permission> children;
}