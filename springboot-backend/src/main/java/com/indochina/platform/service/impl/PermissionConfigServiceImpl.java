package com.indochina.platform.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.indochina.platform.entity.PermissionConfig;
import com.indochina.platform.enums.UserType;
import com.indochina.platform.mapper.PermissionConfigMapper;
import com.indochina.platform.service.PermissionConfigService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 权限配置服务实现类
 */
@Slf4j
@Service
public class PermissionConfigServiceImpl extends ServiceImpl<PermissionConfigMapper, PermissionConfig> 
        implements PermissionConfigService {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public Page<PermissionConfig> pagePermissionConfigs(Page<PermissionConfig> page, 
                                                        UserType userType, 
                                                        String resourceType, 
                                                        Integer isActive) {
        LambdaQueryWrapper<PermissionConfig> queryWrapper = new LambdaQueryWrapper<>();
        
        // 添加查询条件
        if (userType != null) {
            queryWrapper.eq(PermissionConfig::getUserType, userType);
        }
        if (StringUtils.hasText(resourceType)) {
            queryWrapper.eq(PermissionConfig::getResourceType, resourceType);
        }
        if (isActive != null) {
            queryWrapper.eq(PermissionConfig::getIsActive, isActive);
        }
        
        // 按创建时间倒序
        queryWrapper.orderByDesc(PermissionConfig::getCreateTime);
        
        return page(page, queryWrapper);
    }

    @Override
    public List<PermissionConfig> getUserPermissions(UserType userType) {
        LambdaQueryWrapper<PermissionConfig> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(PermissionConfig::getUserType, userType)
                   .eq(PermissionConfig::getIsActive, 1)
                   .orderBy(true, true, PermissionConfig::getResourceType);
        
        return list(queryWrapper);
    }

    @Override
    public PermissionConfig getUserResourcePermission(UserType userType, String resourceType) {
        LambdaQueryWrapper<PermissionConfig> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(PermissionConfig::getUserType, userType)
                   .eq(PermissionConfig::getResourceType, resourceType)
                   .eq(PermissionConfig::getIsActive, 1);
        
        return getOne(queryWrapper);
    }

    @Override
    public Map<String, Object> getUserActualPermissions(UserType userType) {
        Map<String, Object> result = new HashMap<>();
        
        List<PermissionConfig> permissions = getUserPermissions(userType);
        
        for (PermissionConfig config : permissions) {
            try {
                // 解析权限JSON
                Map<String, Object> permissionMap = objectMapper.readValue(
                    config.getPermissions(), 
                    new TypeReference<Map<String, Object>>() {}
                );
                result.put(config.getResourceType(), permissionMap);
            } catch (Exception e) {
                log.error("解析权限配置失败: configId={}, permissions={}", 
                         config.getId(), config.getPermissions(), e);
                // 如果解析失败，使用默认权限（只读）
                Map<String, Object> defaultPermission = new HashMap<>();
                defaultPermission.put("read", true);
                defaultPermission.put("write", false);
                defaultPermission.put("delete", false);
                defaultPermission.put("manage", false);
                result.put(config.getResourceType(), defaultPermission);
            }
        }
        
        return result;
    }

    @Override
    public boolean updatePermissionConfig(Long id, String permissions, String description, Integer isActive) {
        PermissionConfig config = getById(id);
        if (config == null) {
            return false;
        }
        
        // 验证权限JSON格式
        try {
            objectMapper.readValue(permissions, new TypeReference<Map<String, Object>>() {});
        } catch (Exception e) {
            log.error("权限JSON格式错误: {}", permissions, e);
            return false;
        }
        
        config.setPermissions(permissions);
        config.setDescription(description);
        config.setIsActive(isActive);
        
        return updateById(config);
    }

    @Override
    public boolean hasPermission(UserType userType, String resourceType, String permission) {
        // 超级管理员和管理员拥有所有权限
        if (userType == UserType.SUPER_ADMIN || userType == UserType.ADMIN) {
            return true;
        }
        
        PermissionConfig config = getUserResourcePermission(userType, resourceType);
        if (config == null) {
            return false;
        }
        
        try {
            Map<String, Object> permissionMap = objectMapper.readValue(
                config.getPermissions(), 
                new TypeReference<Map<String, Object>>() {}
            );
            
            Object permissionValue = permissionMap.get(permission);
            return permissionValue instanceof Boolean && (Boolean) permissionValue;
        } catch (Exception e) {
            log.error("检查权限失败: userType={}, resourceType={}, permission={}", 
                     userType, resourceType, permission, e);
            return false;
        }
    }
}