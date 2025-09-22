package com.indochina.platform.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.indochina.platform.entity.PermissionConfig;
import com.indochina.platform.enums.UserType;

import java.util.List;
import java.util.Map;

/**
 * 权限配置服务接口
 */
public interface PermissionConfigService extends IService<PermissionConfig> {

    /**
     * 分页查询权限配置
     * @param page 分页参数
     * @param userType 用户类型（可选）
     * @param resourceType 资源类型（可选）
     * @param isActive 是否启用（可选）
     * @return 分页结果
     */
    Page<PermissionConfig> pagePermissionConfigs(Page<PermissionConfig> page, 
                                                 UserType userType, 
                                                 String resourceType, 
                                                 Integer isActive);

    /**
     * 获取用户的所有权限配置
     * @param userType 用户类型
     * @return 权限配置列表
     */
    List<PermissionConfig> getUserPermissions(UserType userType);

    /**
     * 获取用户对特定资源的权限
     * @param userType 用户类型
     * @param resourceType 资源类型
     * @return 权限配置，如果没有则返回null
     */
    PermissionConfig getUserResourcePermission(UserType userType, String resourceType);

    /**
     * 获取用户的实际权限Map
     * @param userType 用户类型
     * @return 权限Map，key为资源类型，value为权限JSON对象
     */
    Map<String, Object> getUserActualPermissions(UserType userType);

    /**
     * 更新权限配置
     * @param id 配置ID
     * @param permissions 权限JSON字符串
     * @param description 权限描述
     * @param isActive 是否启用
     * @return 是否更新成功
     */
    boolean updatePermissionConfig(Long id, String permissions, String description, Integer isActive);

    /**
     * 检查用户是否有特定权限
     * @param userType 用户类型
     * @param resourceType 资源类型
     * @param permission 权限名称（如read、write、delete、manage）
     * @return 是否有权限
     */
    boolean hasPermission(UserType userType, String resourceType, String permission);
}