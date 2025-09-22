package com.indochina.platform.aspect;

import com.indochina.platform.annotation.RequirePermission;
import com.indochina.platform.entity.Permission;
import com.indochina.platform.entity.User;
import com.indochina.platform.exception.BusinessException;
import com.indochina.platform.service.PermissionService;
import com.indochina.platform.service.UserService;
import com.indochina.platform.service.UserRoleService;
import com.indochina.platform.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 权限验证切面
 * 处理@RequirePermission注解的权限验证逻辑
 *
 * @author system
 * @since 2024-01-01
 */
@Aspect
@Component
@RequiredArgsConstructor
@Slf4j
public class PermissionAspect {

    private final PermissionService permissionService;
    private final UserService userService;
    private final UserRoleService userRoleService;

    /**
     * 权限验证切点
     *
     * @param joinPoint 连接点
     * @param requirePermission 权限注解
     */
    @Before("@annotation(requirePermission)")
    public void checkPermission(JoinPoint joinPoint, RequirePermission requirePermission) {
        // 获取当前用户
        Long currentUserId = SecurityUtils.getCurrentUserId();
        if (currentUserId == null) {
            throw new BusinessException("用户未登录");
        }

        // 获取用户信息
        User currentUser = userService.getById(currentUserId);
        if (currentUser == null) {
            throw new BusinessException("用户不存在");
        }

        // 检查用户状态 (1: 启用, 0: 禁用)
        if (currentUser.getStatus() == null || currentUser.getStatus() != 1) {
            throw new BusinessException("用户已被禁用");
        }

        // 超级管理员跳过权限检查
        if (requirePermission.allowSuperAdmin() && isSuperAdmin(currentUser)) {
            log.debug("超级管理员跳过权限检查: {}", currentUser.getUsername());
            return;
        }

        // 获取需要验证的权限编码
        String[] permissionCodes = getPermissionCodes(requirePermission);
        if (permissionCodes.length == 0) {
            log.warn("权限注解未配置权限编码");
            return;
        }

        // 获取用户权限
        Set<String> userPermissions = getUserPermissions(currentUserId);

        // 验证权限
        boolean hasPermission = checkUserPermissions(userPermissions, permissionCodes, requirePermission.logical());

        if (!hasPermission) {
            String method = joinPoint.getSignature().getName();
            String className = joinPoint.getTarget().getClass().getSimpleName();
            log.warn("权限验证失败 - 用户: {}, 方法: {}.{}, 需要权限: {}, 用户权限: {}", 
                    currentUser.getUsername(), className, method, 
                    Arrays.toString(permissionCodes), userPermissions);
            
            String message = StringUtils.hasText(requirePermission.message()) 
                    ? requirePermission.message() 
                    : "权限不足，无法访问该资源";
            throw new BusinessException(message);
        }

        log.debug("权限验证通过 - 用户: {}, 权限: {}", currentUser.getUsername(), Arrays.toString(permissionCodes));
    }

    /**
     * 获取权限编码数组
     *
     * @param requirePermission 权限注解
     * @return 权限编码数组
     */
    private String[] getPermissionCodes(RequirePermission requirePermission) {
        String[] permissions = requirePermission.permissions();
        if (permissions.length > 0) {
            return permissions;
        }
        return requirePermission.value();
    }

    /**
     * 检查是否为超级管理员
     *
     * @param user 用户
     * @return 是否为超级管理员
     */
    private boolean isSuperAdmin(User user) {
        // 可以通过角色编码或特殊标识判断
        if ("SUPER_ADMIN".equals(user.getUsername())) {
            return true;
        }
        
        // 通过UserRoleService获取用户角色
        return userRoleService.getRolesByUserId(user.getId()).stream()
                .anyMatch(role -> "SUPER_ADMIN".equals(role.getRoleCode()));
    }

    /**
     * 获取用户权限集合（带缓存）
     *
     * @param userId 用户ID
     * @return 权限编码集合
     */
    @Cacheable(value = "userPermissions", key = "#userId", unless = "#result == null || #result.isEmpty()")
    public Set<String> getUserPermissions(Long userId) {
        List<Permission> permissions = permissionService.getByUserId(userId);
        return permissions.stream()
                .map(Permission::getPermissionCode)
                .collect(Collectors.toSet());
    }

    /**
     * 检查用户权限
     *
     * @param userPermissions 用户权限集合
     * @param requiredPermissions 需要的权限数组
     * @param logical 逻辑关系
     * @return 是否有权限
     */
    private boolean checkUserPermissions(Set<String> userPermissions, String[] requiredPermissions, RequirePermission.Logical logical) {
        if (userPermissions == null || userPermissions.isEmpty()) {
            return false;
        }

        if (logical == RequirePermission.Logical.AND) {
            // 逻辑与：需要拥有所有权限
            return Arrays.stream(requiredPermissions)
                    .allMatch(userPermissions::contains);
        } else {
            // 逻辑或：拥有其中一个权限即可
            return Arrays.stream(requiredPermissions)
                    .anyMatch(userPermissions::contains);
        }
    }
}