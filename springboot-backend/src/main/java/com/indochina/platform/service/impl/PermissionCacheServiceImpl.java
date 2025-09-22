package com.indochina.platform.service.impl;

import com.indochina.platform.entity.Permission;
import com.indochina.platform.service.PermissionCacheService;
import com.indochina.platform.service.PermissionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 权限缓存服务实现类
 *
 * @author system
 * @since 2024-01-01
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class PermissionCacheServiceImpl implements PermissionCacheService {

    private final CacheManager cacheManager;
    private final PermissionService permissionService;

    @Override
    @CacheEvict(value = "userPermissions", key = "#userId")
    public void evictUserPermissions(Long userId) {
        log.debug("清除用户权限缓存: {}", userId);
    }

    @Override
    @CacheEvict(value = "rolePermissions", key = "#roleId")
    public void evictRolePermissions(Long roleId) {
        log.debug("清除角色权限缓存: {}", roleId);
    }

    @Override
    @CacheEvict(value = "userRoles", key = "#userId")
    public void evictUserRoles(Long userId) {
        log.debug("清除用户角色缓存: {}", userId);
    }

    @Override
    @CacheEvict(value = "permissionTree", allEntries = true)
    public void evictPermissionTree() {
        log.debug("清除权限树缓存");
    }

    @Override
    @CacheEvict(value = "roleTree", allEntries = true)
    public void evictRoleTree() {
        log.debug("清除角色树缓存");
    }

    @Override
    @CacheEvict(value = {"userPermissions", "rolePermissions", "userRoles", "permissionTree", "roleTree"}, allEntries = true)
    public void evictAllPermissionCaches() {
        log.info("清除所有权限相关缓存");
    }

    @Override
    public void evictUserPermissionsBatch(List<Long> userIds) {
        if (userIds == null || userIds.isEmpty()) {
            return;
        }
        
        Cache userPermissionsCache = cacheManager.getCache("userPermissions");
        Cache userRolesCache = cacheManager.getCache("userRoles");
        
        if (userPermissionsCache != null) {
            userIds.forEach(userId -> {
                userPermissionsCache.evict(userId);
                log.debug("批量清除用户权限缓存: {}", userId);
            });
        }
        
        if (userRolesCache != null) {
            userIds.forEach(userId -> {
                userRolesCache.evict(userId);
                log.debug("批量清除用户角色缓存: {}", userId);
            });
        }
    }

    @Override
    public void evictRolePermissionsBatch(List<Long> roleIds) {
        if (roleIds == null || roleIds.isEmpty()) {
            return;
        }
        
        Cache rolePermissionsCache = cacheManager.getCache("rolePermissions");
        
        if (rolePermissionsCache != null) {
            roleIds.forEach(roleId -> {
                rolePermissionsCache.evict(roleId);
                log.debug("批量清除角色权限缓存: {}", roleId);
            });
        }
    }

    @Override
    @Cacheable(value = "userPermissions", key = "#userId", unless = "#result == null || #result.isEmpty()")
    public Set<String> preloadUserPermissions(Long userId) {
        log.debug("预热用户权限缓存: {}", userId);
        List<Permission> permissions = permissionService.getByUserId(userId);
        return permissions.stream()
                .map(Permission::getPermissionCode)
                .collect(Collectors.toSet());
    }

    @Override
    @Cacheable(value = "rolePermissions", key = "#roleId", unless = "#result == null || #result.isEmpty()")
    public Set<String> preloadRolePermissions(Long roleId) {
        log.debug("预热角色权限缓存: {}", roleId);
        List<Permission> permissions = permissionService.getByRoleId(roleId);
        return permissions.stream()
                .map(Permission::getPermissionCode)
                .collect(Collectors.toSet());
    }

    @Override
    public boolean isCacheExists(String cacheName, Object key) {
        Cache cache = cacheManager.getCache(cacheName);
        if (cache == null) {
            return false;
        }
        
        Cache.ValueWrapper valueWrapper = cache.get(key);
        return valueWrapper != null;
    }

    @Override
    public String getCacheStats() {
        StringBuilder stats = new StringBuilder();
        stats.append("权限系统缓存统计:\n");
        
        String[] cacheNames = {"userPermissions", "rolePermissions", "userRoles", "permissionTree", "roleTree"};
        
        for (String cacheName : cacheNames) {
            Cache cache = cacheManager.getCache(cacheName);
            if (cache != null) {
                stats.append(String.format("- %s: 已配置\n", cacheName));
            } else {
                stats.append(String.format("- %s: 未配置\n", cacheName));
            }
        }
        
        return stats.toString();
    }

    /**
     * 权限变更时清除相关缓存
     *
     * @param permissionId 权限ID
     */
    public void evictPermissionRelatedCaches(Long permissionId) {
        // 清除所有用户权限缓存（因为不知道哪些用户受影响）
        Cache userPermissionsCache = cacheManager.getCache("userPermissions");
        if (userPermissionsCache != null) {
            userPermissionsCache.clear();
        }
        
        // 清除所有角色权限缓存
        Cache rolePermissionsCache = cacheManager.getCache("rolePermissions");
        if (rolePermissionsCache != null) {
            rolePermissionsCache.clear();
        }
        
        // 清除权限树缓存
        evictPermissionTree();
        
        log.info("权限变更，清除相关缓存: permissionId={}", permissionId);
    }

    /**
     * 角色变更时清除相关缓存
     *
     * @param roleId 角色ID
     */
    public void evictRoleRelatedCaches(Long roleId) {
        // 清除角色权限缓存
        evictRolePermissions(roleId);
        
        // 清除所有用户权限缓存（因为不知道哪些用户拥有该角色）
        Cache userPermissionsCache = cacheManager.getCache("userPermissions");
        if (userPermissionsCache != null) {
            userPermissionsCache.clear();
        }
        
        // 清除所有用户角色缓存
        Cache userRolesCache = cacheManager.getCache("userRoles");
        if (userRolesCache != null) {
            userRolesCache.clear();
        }
        
        // 清除角色树缓存
        evictRoleTree();
        
        log.info("角色变更，清除相关缓存: roleId={}", roleId);
    }

    /**
     * 用户角色关系变更时清除相关缓存
     *
     * @param userId 用户ID
     * @param roleId 角色ID
     */
    public void evictUserRoleRelatedCaches(Long userId, Long roleId) {
        // 清除用户权限缓存
        evictUserPermissions(userId);
        
        // 清除用户角色缓存
        evictUserRoles(userId);
        
        log.debug("用户角色关系变更，清除相关缓存: userId={}, roleId={}", userId, roleId);
    }

    /**
     * 角色权限关系变更时清除相关缓存
     *
     * @param roleId 角色ID
     * @param permissionId 权限ID
     */
    public void evictRolePermissionRelatedCaches(Long roleId, Long permissionId) {
        // 清除角色权限缓存
        evictRolePermissions(roleId);
        
        // 清除所有用户权限缓存（因为不知道哪些用户拥有该角色）
        Cache userPermissionsCache = cacheManager.getCache("userPermissions");
        if (userPermissionsCache != null) {
            userPermissionsCache.clear();
        }
        
        // 清除权限树缓存
        evictPermissionTree();
        
        log.debug("角色权限关系变更，清除相关缓存: roleId={}, permissionId={}", roleId, permissionId);
    }
}