package com.indochina.platform.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.indochina.platform.entity.Role;
import com.indochina.platform.entity.Permission;

import java.util.List;

/**
 * 角色服务接口
 * 提供角色管理的核心业务逻辑
 *
 * @author system
 * @since 2024-01-15
 */
public interface RoleService extends IService<Role> {

    /**
     * 根据角色代码查询角色
     * @param roleCode 角色代码
     * @return 角色对象
     */
    Role getRoleByCode(String roleCode);

    /**
     * 根据角色名称查询角色
     * @param roleName 角色名称
     * @return 角色信息
     */
    Role getRoleByName(String roleName);

    /**
     * 分页查询角色
     * @param page 分页参数
     * @param roleName 角色名称（可选）
     * @param status 状态（可选）
     * @return 分页结果
     */
    Page<Role> pageRoles(Page<Role> page, String roleName, Integer status);

    /**
     * 分页查询角色列表（扩展版本）
     * @param page 分页参数
     * @param roleName 角色名称（可选）
     * @param roleCode 角色编码（可选）
     * @param status 角色状态（可选）
     * @return 分页结果
     */
    Page<Role> getRoleList(Page<Role> page, String roleName, String roleCode, Integer status);

    /**
     * 根据用户ID查询用户拥有的角色列表
     * @param userId 用户ID
     * @return 角色列表
     */
    List<Role> getRolesByUserId(Long userId);

    /**
     * 获取启用状态的角色列表
     * @return 角色列表
     */
    List<Role> getEnabledRoles();

    /**
     * 获取所有启用状态的角色
     * @return 角色列表
     */
    List<Role> getActiveRoles();

    /**
     * 创建角色
     * @param role 角色信息
     * @return 创建结果
     */
    boolean createRole(Role role);

    /**
     * 更新角色信息
     * @param role 角色信息
     * @return 更新结果
     */
    boolean updateRole(Role role);

    /**
     * 删除角色
     * @param roleId 角色ID
     * @return 删除结果
     */
    boolean deleteRole(Long roleId);

    /**
     * 批量删除角色
     * @param roleIds 角色ID列表
     * @return 删除结果
     */
    boolean deleteRoles(List<Long> roleIds);

    /**
     * 更新角色状态
     * @param roleId 角色ID
     * @param status 状态（1-启用，0-禁用）
     * @return 更新结果
     */
    boolean updateRoleStatus(Long roleId, Integer status);

    /**
     * 为角色分配权限
     * @param roleId 角色ID
     * @param permissionIds 权限ID列表
     * @return 分配结果
     */
    boolean assignPermissions(Long roleId, List<Long> permissionIds);

    /**
     * 获取角色拥有的权限列表
     * @param roleId 角色ID
     * @return 权限列表
     */
    List<Permission> getRolePermissions(Long roleId);

    /**
     * 移除角色的权限
     * @param roleId 角色ID
     * @param permissionIds 权限ID列表
     * @return 移除结果
     */
    boolean removePermissions(Long roleId, List<Long> permissionIds);

    /**
     * 检查角色代码是否已存在
     * @param roleCode 角色代码
     * @param excludeId 排除的角色ID（用于更新时检查）
     * @return 是否存在
     */
    boolean existsByRoleCode(String roleCode, Long excludeId);

    /**
     * 检查角色编码是否存在
     * @param roleCode 角色编码
     * @param excludeId 排除的角色ID（用于更新时检查）
     * @return 是否存在
     */
    boolean isRoleCodeExists(String roleCode, Long excludeId);

    /**
     * 检查角色名称是否存在
     * @param roleName 角色名称
     * @param excludeId 排除的角色ID（用于更新时检查）
     * @return 是否存在
     */
    boolean isRoleNameExists(String roleName, Long excludeId);

    /**
     * 检查角色是否可以删除
     * @param roleId 角色ID
     * @return 是否可以删除
     */
    boolean canDelete(Long roleId);

    /**
     * 统计角色数量
     * @param status 状态（可选）
     * @return 角色数量
     */
    long countRoles(Integer status);
}