package com.indochina.platform.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.indochina.platform.entity.Permission;
import com.indochina.platform.entity.RolePermission;

import java.util.List;

/**
 * 角色权限关联服务接口
 * 提供角色权限分配、查询等功能
 *
 * @author system
 * @since 2024-01-01
 */
public interface RolePermissionService extends IService<RolePermission> {

    /**
     * 根据角色ID获取权限列表
     *
     * @param roleId 角色ID
     * @return 权限列表
     */
    List<Permission> getPermissionsByRoleId(Long roleId);

    /**
     * 根据权限ID获取角色ID列表
     *
     * @param permissionId 权限ID
     * @return 角色ID列表
     */
    List<Long> getRoleIdsByPermissionId(Long permissionId);

    /**
     * 为角色分配权限
     *
     * @param roleId 角色ID
     * @param permissionIds 权限ID列表
     * @return 分配结果
     */
    boolean assignPermissionsToRole(Long roleId, List<Long> permissionIds);

    /**
     * 移除角色的权限
     *
     * @param roleId 角色ID
     * @param permissionIds 权限ID列表
     * @return 移除结果
     */
    boolean removePermissionsFromRole(Long roleId, List<Long> permissionIds);

    /**
     * 移除角色的所有权限
     *
     * @param roleId 角色ID
     * @return 移除结果
     */
    boolean removeAllPermissionsFromRole(Long roleId);

    /**
     * 移除权限的所有角色关联
     *
     * @param permissionId 权限ID
     * @return 移除结果
     */
    boolean removeAllRolesFromPermission(Long permissionId);

    /**
     * 检查角色是否拥有指定权限
     *
     * @param roleId 角色ID
     * @param permissionId 权限ID
     * @return 是否拥有权限
     */
    boolean hasPermission(Long roleId, Long permissionId);

    /**
     * 检查角色是否拥有指定权限编码
     *
     * @param roleId 角色ID
     * @param permissionCode 权限编码
     * @return 是否拥有权限
     */
    boolean hasPermissionByCode(Long roleId, String permissionCode);

    /**
     * 批量为角色分配权限
     *
     * @param roleIds 角色ID列表
     * @param permissionId 权限ID
     * @return 分配结果
     */
    boolean assignPermissionToRoles(List<Long> roleIds, Long permissionId);

    /**
     * 批量移除角色的权限
     *
     * @param roleIds 角色ID列表
     * @param permissionId 权限ID
     * @return 移除结果
     */
    boolean removePermissionFromRoles(List<Long> roleIds, Long permissionId);

    /**
     * 获取拥有指定权限的角色数量
     *
     * @param permissionId 权限ID
     * @return 角色数量
     */
    long countRolesByPermissionId(Long permissionId);

    /**
     * 获取角色的权限数量
     *
     * @param roleId 角色ID
     * @return 权限数量
     */
    long countPermissionsByRoleId(Long roleId);

    /**
     * 同步角色权限（先清除再分配）
     *
     * @param roleId 角色ID
     * @param permissionIds 权限ID列表
     * @return 同步结果
     */
    boolean syncRolePermissions(Long roleId, List<Long> permissionIds);

    /**
     * 根据用户ID获取所有权限（通过角色关联）
     *
     * @param userId 用户ID
     * @return 权限列表
     */
    List<Permission> getPermissionsByUserId(Long userId);

    /**
     * 检查用户是否拥有指定权限（通过角色关联）
     *
     * @param userId 用户ID
     * @param permissionCode 权限编码
     * @return 是否拥有权限
     */
    boolean userHasPermission(Long userId, String permissionCode);

    /**
     * 获取角色权限树（包含层级结构）
     *
     * @param roleId 角色ID
     * @return 权限树列表
     */
    List<Permission> getRolePermissionTree(Long roleId);

    /**
     * 批量检查角色是否拥有权限
     *
     * @param roleId 角色ID
     * @param permissionCodes 权限编码列表
     * @return 权限检查结果映射
     */
    java.util.Map<String, Boolean> batchCheckPermissions(Long roleId, List<String> permissionCodes);
}