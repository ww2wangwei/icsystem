package com.indochina.platform.config;

import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.concurrent.ConcurrentMapCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

/**
 * 缓存配置类
 * 配置权限系统的缓存机制
 *
 * @author system
 * @since 2024-01-01
 */
@Configuration
@EnableCaching
public class CacheConfig {

    /**
     * 默认缓存管理器
     * 使用内存缓存，适用于单机部署
     * 生产环境建议使用Redis缓存
     *
     * @return 缓存管理器
     */
    @Bean
    @Primary
    public CacheManager cacheManager() {
        ConcurrentMapCacheManager cacheManager = new ConcurrentMapCacheManager();
        
        // 预设缓存名称
        cacheManager.setCacheNames(java.util.Arrays.asList(
            "userPermissions",     // 用户权限缓存
            "rolePermissions",     // 角色权限缓存
            "userRoles",           // 用户角色缓存
            "permissionTree",      // 权限树缓存
            "roleTree",            // 角色树缓存
            "systemConfig"         // 系统配置缓存
        ));
        
        // 允许运行时创建缓存
        cacheManager.setAllowNullValues(false);
        
        return cacheManager;
    }
}