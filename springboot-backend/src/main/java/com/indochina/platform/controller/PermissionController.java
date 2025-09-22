package com.indochina.platform.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.indochina.platform.common.R;
import com.indochina.platform.entity.PermissionConfig;
import com.indochina.platform.enums.UserType;
import com.indochina.platform.service.PermissionConfigService;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 权限配置管理控制器
 */
@RestController
@RequestMapping("/permissions")
public class PermissionController {

    @Autowired
    private PermissionConfigService permissionConfigService;

    /**
     * 获取权限配置列表
     */
    @GetMapping("/config")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN')")
    public R<Page<PermissionConfig>> getPermissionConfigs(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            @RequestParam(required = false) String userType,
            @RequestParam(required = false) String resourceType,
            @RequestParam(required = false) Integer isActive) {
        
        Page<PermissionConfig> page = new Page<>(current, size);
        UserType userTypeEnum = null;
        
        if (userType != null) {
            try {
                userTypeEnum = UserType.fromValue(userType);
            } catch (Exception e) {
                return R.failed("无效的用户类型: " + userType);
            }
        }
        
        Page<PermissionConfig> result = permissionConfigService.pagePermissionConfigs(
            page, userTypeEnum, resourceType, isActive);
        
        return R.success(result);
    }

    /**
     * 更新权限配置
     */
    @PutMapping("/config/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public R<Void> updatePermissionConfig(
            @PathVariable Long id,
            @RequestBody UpdatePermissionRequest request) {
        
        boolean success = permissionConfigService.updatePermissionConfig(
            id, request.getPermissions(), request.getDescription(), request.getIsActive());
        
        if (success) {
            return R.success(null);
        } else {
            return R.failed("更新权限配置失败");
        }
    }

    /**
     * 获取用户权限
     */
    @GetMapping("/user/{userId}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN') or authentication.name == #userId.toString()")
    public R<Map<String, Object>> getUserPermissions(@PathVariable Long userId) {
        // 注意：这里需要根据userId查询用户类型，简化起见直接从请求参数获取
        // 实际项目中应该通过UserService查询用户信息
        return R.failed("功能待完善：需要根据userId查询用户类型");
    }

    /**
     * 根据用户类型获取权限
     */
    @GetMapping("/usertype/{userType}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN')")
    public R<Map<String, Object>> getPermissionsByUserType(@PathVariable String userType) {
        UserType userTypeEnum;
        try {
            userTypeEnum = UserType.fromValue(userType);
            if (userTypeEnum == null) {
                return R.failed("无效的用户类型: " + userType);
            }
        } catch (Exception e) {
            return R.failed("无效的用户类型: " + userType);
        }
        
        Map<String, Object> permissions = permissionConfigService.getUserActualPermissions(userTypeEnum);
        return R.success(permissions);
    }

    /**
     * 检查权限
     */
    @GetMapping("/check")
    @PreAuthorize("isAuthenticated()")
    public R<Boolean> checkPermission(
            @RequestParam String userType,
            @RequestParam String resourceType,
            @RequestParam String permission) {
        
        UserType userTypeEnum;
        try {
            userTypeEnum = UserType.fromValue(userType);
            if (userTypeEnum == null) {
                return R.failed("无效的用户类型: " + userType);
            }
        } catch (Exception e) {
            return R.failed("无效的用户类型: " + userType);
        }
        
        boolean hasPermission = permissionConfigService.hasPermission(userTypeEnum, resourceType, permission);
        return R.success(hasPermission);
    }

    /**
     * 更新权限配置请求参数
     */
    @Data
    static class UpdatePermissionRequest {
        private String permissions;
        private String description;
        private Integer isActive;
    }
}