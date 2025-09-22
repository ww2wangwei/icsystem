package com.indochina.platform.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.indochina.platform.common.R;
import com.indochina.platform.entity.Role;
import com.indochina.platform.entity.UserRole;
import com.indochina.platform.service.UserRoleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 用户角色管理控制器
 * 提供用户角色分配、查询等功能
 *
 * @author system
 * @since 2024-01-01
 */
@Tag(name = "用户角色管理", description = "用户角色分配相关接口")
@RestController
@RequestMapping("/api/admin/user-roles")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN')")
public class UserRoleController {

    private final UserRoleService userRoleService;

    /**
     * 分页查询用户角色关系列表
     *
     * @param current 当前页码
     * @param size 每页大小
     * @param username 用户名（可选）
     * @param roleId 角色ID（可选）
     * @return 分页结果
     */
    @Operation(summary = "分页查询用户角色关系列表")
    @GetMapping("/page")
    public R<Page<UserRole>> getUserRolePage(
            @Parameter(description = "当前页码") @RequestParam(defaultValue = "1") Long current,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") Long size,
            @Parameter(description = "用户名") @RequestParam(required = false) String username,
            @Parameter(description = "角色ID") @RequestParam(required = false) Long roleId) {
        
        Page<UserRole> page = new Page<>(current, size);
        Page<UserRole> result = userRoleService.pageUserRoles(page, username, roleId);
        
        return R.success(result);
    }

    /**
     * 根据用户ID获取角色列表
     *
     * @param userId 用户ID
     * @return 角色列表
     */
    @Operation(summary = "根据用户ID获取角色列表")
    @GetMapping("/user/{userId}")
    public R<List<Role>> getRolesByUserId(@Parameter(description = "用户ID") @PathVariable Long userId) {
        List<Role> roles = userRoleService.getRolesByUserId(userId);
        return R.success(roles);
    }

    /**
     * 根据角色ID获取用户ID列表
     *
     * @param roleId 角色ID
     * @return 用户ID列表
     */
    @Operation(summary = "根据角色ID获取用户ID列表")
    @GetMapping("/role/{roleId}/users")
    public R<List<Long>> getUserIdsByRoleId(@Parameter(description = "角色ID") @PathVariable Long roleId) {
        List<Long> userIds = userRoleService.getUserIdsByRoleId(roleId);
        return R.success(userIds);
    }

    /**
     * 为用户分配角色
     *
     * @param userId 用户ID
     * @param roleIds 角色ID列表
     * @return 分配结果
     */
    @Operation(summary = "为用户分配角色")
    @PostMapping("/user/{userId}/assign")
    public R<Void> assignRolesToUser(
            @Parameter(description = "用户ID") @PathVariable Long userId,
            @RequestBody List<Long> roleIds) {
        boolean success = userRoleService.assignRolesToUser(userId, roleIds);
        if (success) {
            return R.success(null, "角色分配成功");
        } else {
            return R.failed("角色分配失败");
        }
    }

    /**
     * 移除用户的角色
     *
     * @param userId 用户ID
     * @param roleIds 角色ID列表
     * @return 移除结果
     */
    @Operation(summary = "移除用户的角色")
    @DeleteMapping("/user/{userId}/remove")
    public R<Void> removeRolesFromUser(
            @Parameter(description = "用户ID") @PathVariable Long userId,
            @RequestBody List<Long> roleIds) {
        boolean success = userRoleService.removeRolesFromUser(userId, roleIds);
        if (success) {
            return R.success(null, "角色移除成功");
        } else {
            return R.failed("角色移除失败");
        }
    }

    /**
     * 移除用户的所有角色
     *
     * @param userId 用户ID
     * @return 移除结果
     */
    @Operation(summary = "移除用户的所有角色")
    @DeleteMapping("/user/{userId}/clear")
    public R<Void> removeAllRolesFromUser(@Parameter(description = "用户ID") @PathVariable Long userId) {
        boolean success = userRoleService.removeAllRolesFromUser(userId);
        if (success) {
            return R.success(null, "用户角色清除成功");
        } else {
            return R.failed("用户角色清除失败");
        }
    }

    /**
     * 移除角色的所有用户关联
     *
     * @param roleId 角色ID
     * @return 移除结果
     */
    @Operation(summary = "移除角色的所有用户关联")
    @DeleteMapping("/role/{roleId}/clear")
    public R<Void> removeAllUsersFromRole(@Parameter(description = "角色ID") @PathVariable Long roleId) {
        boolean success = userRoleService.removeAllUsersFromRole(roleId);
        if (success) {
            return R.success(null, "角色用户关联清除成功");
        } else {
            return R.failed("角色用户关联清除失败");
        }
    }

    /**
     * 检查用户是否拥有指定角色
     *
     * @param userId 用户ID
     * @param roleId 角色ID
     * @return 是否拥有角色
     */
    @Operation(summary = "检查用户是否拥有指定角色")
    @GetMapping("/user/{userId}/has-role/{roleId}")
    public R<Boolean> hasRole(
            @Parameter(description = "用户ID") @PathVariable Long userId,
            @Parameter(description = "角色ID") @PathVariable Long roleId) {
        boolean hasRole = userRoleService.hasRole(userId, roleId);
        return R.success(hasRole);
    }

    /**
     * 检查用户是否拥有指定角色编码
     *
     * @param userId 用户ID
     * @param roleCode 角色编码
     * @return 是否拥有角色
     */
    @Operation(summary = "检查用户是否拥有指定角色编码")
    @GetMapping("/user/{userId}/has-role-code/{roleCode}")
    public R<Boolean> hasRoleByCode(
            @Parameter(description = "用户ID") @PathVariable Long userId,
            @Parameter(description = "角色编码") @PathVariable String roleCode) {
        boolean hasRole = userRoleService.hasRoleByCode(userId, roleCode);
        return R.success(hasRole);
    }

    /**
     * 批量为用户分配角色
     *
     * @param userIds 用户ID列表
     * @param roleId 角色ID
     * @return 分配结果
     */
    @Operation(summary = "批量为用户分配角色")
    @PostMapping("/batch-assign")
    public R<Void> assignRoleToUsers(
            @RequestBody List<Long> userIds,
            @Parameter(description = "角色ID") @RequestParam Long roleId) {
        boolean success = userRoleService.assignRoleToUsers(userIds, roleId);
        if (success) {
            return R.success(null, "批量角色分配成功");
        } else {
            return R.failed("批量角色分配失败");
        }
    }

    /**
     * 批量移除用户的角色
     *
     * @param userIds 用户ID列表
     * @param roleId 角色ID
     * @return 移除结果
     */
    @Operation(summary = "批量移除用户的角色")
    @DeleteMapping("/batch-remove")
    public R<Void> removeRoleFromUsers(
            @RequestBody List<Long> userIds,
            @Parameter(description = "角色ID") @RequestParam Long roleId) {
        boolean success = userRoleService.removeRoleFromUsers(userIds, roleId);
        if (success) {
            return R.success(null, "批量角色移除成功");
        } else {
            return R.failed("批量角色移除失败");
        }
    }

    /**
     * 获取拥有指定角色的用户数量
     *
     * @param roleId 角色ID
     * @return 用户数量
     */
    @Operation(summary = "获取拥有指定角色的用户数量")
    @GetMapping("/role/{roleId}/user-count")
    public R<Long> countUsersByRoleId(@Parameter(description = "角色ID") @PathVariable Long roleId) {
        long count = userRoleService.countUsersByRoleId(roleId);
        return R.success(count);
    }

    /**
     * 获取用户的角色数量
     *
     * @param userId 用户ID
     * @return 角色数量
     */
    @Operation(summary = "获取用户的角色数量")
    @GetMapping("/user/{userId}/role-count")
    public R<Long> countRolesByUserId(@Parameter(description = "用户ID") @PathVariable Long userId) {
        long count = userRoleService.countRolesByUserId(userId);
        return R.success(count);
    }

    /**
     * 同步用户角色（先清除再分配）
     *
     * @param userId 用户ID
     * @param roleIds 角色ID列表
     * @return 同步结果
     */
    @Operation(summary = "同步用户角色")
    @PutMapping("/user/{userId}/sync")
    public R<Void> syncUserRoles(
            @Parameter(description = "用户ID") @PathVariable Long userId,
            @RequestBody List<Long> roleIds) {
        boolean success = userRoleService.syncUserRoles(userId, roleIds);
        if (success) {
            return R.success(null, "用户角色同步成功");
        } else {
            return R.failed("用户角色同步失败");
        }
    }
}