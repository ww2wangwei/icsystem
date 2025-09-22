package com.indochina.platform.service;

import java.util.List;
import java.util.Set;

/**
 * 权限缓存服务接口
 * 管理权限相关的缓存操作
 *
 * @author system
 * @since 2024-01-01
 */
public interface PermissionCacheService {

    /**
     * 清除用户权限缓存
     *
     * @param userId 用户ID
     */
    void evictUserPermissions(Long userId);

    /**
     * 清除角色权限缓存
     *
     * @param roleId 角色ID
     */
    void evictRolePermissions(Long roleId);

    /**
     * 清除用户角色缓存
     *
     * @param userId 用户ID
     */
    void evictUserRoles(Long userId);

    /**
     * 清除权限树缓存
     */
    void evictPermissionTree();

    /**
     * 清除角色树缓存
     */
    void evictRoleTree();

    /**
     * 清除所有权限相关缓存
     */
    void evictAllPermissionCaches();

    /**
     * 批量清除用户权限缓存
     *
     * @param userIds 用户ID列表
     */
    void evictUserPermissionsBatch(List<Long> userIds);

    /**
     * 批量清除角色权限缓存
     *
     * @param roleIds 角色ID列表
     */
    void evictRolePermissionsBatch(List<Long> roleIds);

    /**
     * 预热用户权限缓存
     *
     * @param userId 用户ID
     * @return 用户权限集合
     */
    Set<String> preloadUserPermissions(Long userId);

    /**
     * 预热角色权限缓存
     *
     * @param roleId 角色ID
     * @return 角色权限集合
     */
    Set<String> preloadRolePermissions(Long roleId);

    /**
     * 检查缓存是否存在
     *
     * @param cacheName 缓存名称
     * @param key 缓存键
     * @return 是否存在
     */
    boolean isCacheExists(String cacheName, Object key);

    /**
     * 获取缓存统计信息
     *
     * @return 缓存统计信息
     */
    String getCacheStats();
}