package com.indochina.platform.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.indochina.platform.entity.Permission;

import java.util.List;

/**
 * 权限服务接口
 */
public interface PermissionService extends IService<Permission> {

    /**
     * 分页查询权限列表
     * @param page 分页对象
     * @param permissionName 权限名称（可选）
     * @param permissionType 权限类型（可选）
     * @param status 状态（可选）
     * @return 分页结果
     */
    IPage<Permission> pagePermissions(Page<Permission> page, String permissionName, Integer permissionType, Integer status);

    /**
     * 根据权限编码查询权限
     * @param permissionCode 权限编码
     * @return 权限对象
     */
    Permission getByPermissionCode(String permissionCode);

    /**
     * 根据权限类型查询权限列表
     * @param permissionType 权限类型
     * @return 权限列表
     */
    List<Permission> getByPermissionType(Integer permissionType);

    /**
     * 获取所有启用的权限
     * @return 权限列表
     */
    List<Permission> getEnabledPermissions();

    /**
     * 根据父级ID查询子权限列表
     * @param parentId 父级权限ID
     * @return 权限列表
     */
    List<Permission> getByParentId(Long parentId);

    /**
     * 获取根权限列表（父级ID为0或null）
     * @return 根权限列表
     */
    List<Permission> getRootPermissions();

    /**
     * 构建权限树
     * @return 权限树列表
     */
    List<Permission> buildPermissionTree();

    /**
     * 根据角色ID查询权限列表
     * @param roleId 角色ID
     * @return 权限列表
     */
    List<Permission> getByRoleId(Long roleId);

    /**
     * 根据用户ID查询权限列表
     * @param userId 用户ID
     * @return 权限列表
     */
    List<Permission> getByUserId(Long userId);

    /**
     * 检查权限编码是否存在
     * @param permissionCode 权限编码
     * @param excludeId 排除的权限ID
     * @return 是否存在
     */
    boolean existsByPermissionCode(String permissionCode, Long excludeId);

    /**
     * 更新权限状态
     * @param id 权限ID
     * @param status 新状态
     * @return 是否成功
     */
    boolean updateStatus(Long id, Integer status);

    /**
     * 统计权限数量
     * @param status 状态（可选）
     * @return 权限数量
     */
    Long countByStatus(Integer status);

    /**
     * 检查用户是否拥有指定权限
     * @param userId 用户ID
     * @param permissionCode 权限编码
     * @return 是否拥有权限
     */
    boolean hasPermission(Long userId, String permissionCode);

    /**
     * 获取用户权限编码列表
     * @param userId 用户ID
     * @return 权限编码列表
     */
    List<String> getUserPermissionCodes(Long userId);

    /**
     * 验证权限层级关系
     * @param parentId 父级权限ID
     * @param childId 子权限ID
     * @return 是否存在循环依赖
     */
    boolean validatePermissionHierarchy(Long parentId, Long childId);

    /**
     * 删除权限及其子权限
     * @param id 权限ID
     * @return 是否成功
     */
    boolean deleteWithChildren(Long id);
}