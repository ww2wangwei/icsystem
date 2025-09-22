package com.indochina.platform.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.indochina.platform.entity.Role;
import com.indochina.platform.entity.UserRole;

import java.util.List;

/**
 * 用户角色关联服务接口
 * 提供用户角色分配、查询等功能
 *
 * @author system
 * @since 2024-01-01
 */
public interface UserRoleService extends IService<UserRole> {

    /**
     * 分页查询用户角色关系列表
     *
     * @param page 分页参数
     * @param username 用户名（可选）
     * @param roleId 角色ID（可选）
     * @return 分页结果
     */
    Page<UserRole> pageUserRoles(Page<UserRole> page, String username, Long roleId);

    /**
     * 根据用户ID获取角色列表
     *
     * @param userId 用户ID
     * @return 角色列表
     */
    List<Role> getRolesByUserId(Long userId);

    /**
     * 根据角色ID获取用户ID列表
     *
     * @param roleId 角色ID
     * @return 用户ID列表
     */
    List<Long> getUserIdsByRoleId(Long roleId);

    /**
     * 为用户分配角色
     *
     * @param userId 用户ID
     * @param roleIds 角色ID列表
     * @return 分配结果
     */
    boolean assignRolesToUser(Long userId, List<Long> roleIds);

    /**
     * 移除用户的角色
     *
     * @param userId 用户ID
     * @param roleIds 角色ID列表
     * @return 移除结果
     */
    boolean removeRolesFromUser(Long userId, List<Long> roleIds);

    /**
     * 移除用户的所有角色
     *
     * @param userId 用户ID
     * @return 移除结果
     */
    boolean removeAllRolesFromUser(Long userId);

    /**
     * 移除角色的所有用户关联
     *
     * @param roleId 角色ID
     * @return 移除结果
     */
    boolean removeAllUsersFromRole(Long roleId);

    /**
     * 检查用户是否拥有指定角色
     *
     * @param userId 用户ID
     * @param roleId 角色ID
     * @return 是否拥有角色
     */
    boolean hasRole(Long userId, Long roleId);

    /**
     * 检查用户是否拥有指定角色编码
     *
     * @param userId 用户ID
     * @param roleCode 角色编码
     * @return 是否拥有角色
     */
    boolean hasRoleByCode(Long userId, String roleCode);

    /**
     * 批量为用户分配角色
     *
     * @param userIds 用户ID列表
     * @param roleId 角色ID
     * @return 分配结果
     */
    boolean assignRoleToUsers(List<Long> userIds, Long roleId);

    /**
     * 批量移除用户的角色
     *
     * @param userIds 用户ID列表
     * @param roleId 角色ID
     * @return 移除结果
     */
    boolean removeRoleFromUsers(List<Long> userIds, Long roleId);

    /**
     * 获取拥有指定角色的用户数量
     *
     * @param roleId 角色ID
     * @return 用户数量
     */
    long countUsersByRoleId(Long roleId);

    /**
     * 获取用户的角色数量
     *
     * @param userId 用户ID
     * @return 角色数量
     */
    long countRolesByUserId(Long userId);

    /**
     * 同步用户角色（先清除再分配）
     *
     * @param userId 用户ID
     * @param roleIds 角色ID列表
     * @return 同步结果
     */
    boolean syncUserRoles(Long userId, List<Long> roleIds);
}