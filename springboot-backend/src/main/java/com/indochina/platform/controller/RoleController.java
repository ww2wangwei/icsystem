package com.indochina.platform.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.indochina.platform.common.R;
import com.indochina.platform.entity.Permission;
import com.indochina.platform.entity.Role;
import com.indochina.platform.service.RoleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 角色管理控制器
 * 提供角色的增删改查、权限分配等功能
 */
@Tag(name = "角色管理", description = "角色管理相关接口")
@RestController
@RequestMapping("/api/admin/roles")
@PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN')")
public class RoleController {

    @Autowired
    private RoleService roleService;

    /**
     * 获取角色列表（默认分页查询）
     * @param current 当前页码
     * @param size 每页大小
     * @param roleName 角色名称（可选）
     * @param status 状态（可选）
     * @return 分页结果
     */
    @Operation(summary = "获取角色列表")
    @GetMapping
    public R<Page<Role>> getRoles(
            @Parameter(description = "当前页码") @RequestParam(defaultValue = "1") Long current,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") Long size,
            @Parameter(description = "角色名称") @RequestParam(required = false) String roleName,
            @Parameter(description = "状态") @RequestParam(required = false) Integer status) {
        
        Page<Role> page = new Page<>(current, size);
        Page<Role> result = roleService.pageRoles(page, roleName, status);
        
        return R.success(result);
    }

    /**
     * 分页查询角色列表
     * @param current 当前页码
     * @param size 每页大小
     * @param roleName 角色名称（可选）
     * @param status 状态（可选）
     * @return 分页结果
     */
    @Operation(summary = "分页查询角色列表")
    @GetMapping("/page")
    public R<Page<Role>> getRolePage(
            @Parameter(description = "当前页码") @RequestParam(defaultValue = "1") Long current,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") Long size,
            @Parameter(description = "角色名称") @RequestParam(required = false) String roleName,
            @Parameter(description = "状态") @RequestParam(required = false) Integer status) {
        
        Page<Role> page = new Page<>(current, size);
        Page<Role> result = roleService.pageRoles(page, roleName, status);
        
        return R.success(result);
    }

    /**
     * 获取所有启用的角色列表
     * @return 角色列表
     */
    @Operation(summary = "获取所有启用的角色列表")
    @GetMapping("/enabled")
    public R<List<Role>> getEnabledRoles() {
        List<Role> roles = roleService.getEnabledRoles();
        return R.success(roles);
    }

    /**
     * 获取所有角色列表
     * @return 角色列表
     */
    @Operation(summary = "获取所有角色列表")
    @GetMapping("/list")
    public R<List<Role>> getRoleList() {
        List<Role> roles = roleService.list();
        return R.success(roles);
    }

    /**
     * 根据ID获取角色详情
     * @param id 角色ID
     * @return 角色详情
     */
    @Operation(summary = "根据ID获取角色详情")
    @GetMapping("/{id}")
    public R<Role> getRoleById(@Parameter(description = "角色ID") @PathVariable Long id) {
        Role role = roleService.getById(id);
        if (role == null) {
            return R.failed("角色不存在");
        }
        
        return R.success(role);
    }

    /**
     * 添加角色
     * @param request 角色信息
     * @return 添加结果
     */
    @Operation(summary = "添加角色")
    @PostMapping
    public R<Role> addRole(@Valid @RequestBody AddRoleRequest request) {
        // 检查角色代码是否已存在
        if (roleService.existsByRoleCode(request.getRoleCode(), null)) {
            return R.failed("角色代码已存在");
        }
        
        // 创建角色对象
        Role role = new Role();
        role.setRoleName(request.getRoleName());
        role.setRoleCode(request.getRoleCode());
        role.setDescription(request.getDescription());
        role.setSortOrder(request.getSortOrder() != null ? request.getSortOrder() : 0);
        role.setStatus(request.getStatus() != null ? request.getStatus() : 1);
        
        boolean result = roleService.save(role);
        if (result) {
            return R.success(role, "角色添加成功");
        } else {
            return R.failed("角色添加失败");
        }
    }

    /**
     * 更新角色信息
     * @param id 角色ID
     * @param request 更新请求
     * @return 更新结果
     */
    @PutMapping("/{id}")
    public R<Role> updateRole(@PathVariable Long id, @Valid @RequestBody UpdateRoleRequest request) {
        Role role = roleService.getById(id);
        if (role == null) {
            return R.failed("角色不存在");
        }
        
        // 检查角色代码是否被其他角色使用
        if (StringUtils.hasText(request.getRoleCode()) && !request.getRoleCode().equals(role.getRoleCode())) {
            if (roleService.existsByRoleCode(request.getRoleCode(), id)) {
                return R.failed("角色代码已被使用");
            }
            role.setRoleCode(request.getRoleCode());
        }
        
        // 更新其他字段
        if (StringUtils.hasText(request.getRoleName())) {
            role.setRoleName(request.getRoleName());
        }
        if (request.getDescription() != null) {
            role.setDescription(request.getDescription());
        }
        if (request.getSortOrder() != null) {
            role.setSortOrder(request.getSortOrder());
        }
        if (request.getStatus() != null) {
            role.setStatus(request.getStatus());
        }
        
        boolean result = roleService.updateById(role);
        if (result) {
            return R.success(role, "角色更新成功");
        } else {
            return R.failed("角色更新失败");
        }
    }

    /**
     * 删除角色
     * @param id 角色ID
     * @return 删除结果
     */
    @DeleteMapping("/{id}")
    public R<Void> deleteRole(@PathVariable Long id) {
        // 检查角色是否可以删除
        if (!roleService.canDelete(id)) {
            return R.failed("该角色不能删除（系统内置角色或正在被使用）");
        }
        
        Role role = roleService.getById(id);
        if (role == null) {
            return R.failed("角色不存在");
        }
        
        boolean result = roleService.removeById(id);
        if (result) {
            return R.success(null, "角色删除成功");
        } else {
            return R.failed("角色删除失败");
        }
    }

    /**
     * 更新角色状态
     * @param id 角色ID
     * @param request 状态更新请求
     * @return 更新结果
     */
    @PutMapping("/{id}/status")
    public R<Void> updateRoleStatus(@PathVariable Long id, @Valid @RequestBody UpdateStatusRequest request) {
        Role role = roleService.getById(id);
        if (role == null) {
            return R.failed("角色不存在");
        }
        
        role.setStatus(request.getStatus());
        boolean result = roleService.updateById(role);
        if (result) {
            String statusText = request.getStatus() == 1 ? "启用" : "禁用";
            return R.success(null, "角色" + statusText + "成功");
        } else {
            return R.failed("角色状态更新失败");
        }
    }

    /**
     * 添加角色请求参数
     */
    @Data
    static class AddRoleRequest {
        @NotBlank(message = "角色名称不能为空")
        private String roleName;
        
        @NotBlank(message = "角色代码不能为空")
        private String roleCode;
        
        private String description;
        private Integer sortOrder;
        private Integer status;
    }

    /**
     * 更新角色请求参数
     */
    @Data
    static class UpdateRoleRequest {
        private String roleName;
        private String roleCode;
        private String description;
        private Integer sortOrder;
        private Integer status;
    }

    /**
     * 更新角色状态请求参数
     */
    @Data
    static class UpdateStatusRequest {
        @NotNull(message = "状态不能为空")
        private Integer status;
    }

    /**
     * 获取角色的权限列表
     * @param roleId 角色ID
     * @return 权限列表
     */
    @Operation(summary = "获取角色的权限列表")
    @GetMapping("/{roleId}/permissions")
    public R<List<Permission>> getRolePermissions(@Parameter(description = "角色ID") @PathVariable Long roleId) {
        List<Permission> permissions = roleService.getRolePermissions(roleId);
        return R.success(permissions);
    }

    /**
     * 为角色分配权限
     * @param roleId 角色ID
     * @param permissionIds 权限ID列表
     * @return 分配结果
     */
    @Operation(summary = "为角色分配权限")
    @PostMapping("/{roleId}/permissions")
    public R<Void> assignPermissions(
            @Parameter(description = "角色ID") @PathVariable Long roleId,
            @RequestBody List<Long> permissionIds) {
        boolean success = roleService.assignPermissions(roleId, permissionIds);
        if (success) {
            return R.success(null, "权限分配成功");
        } else {
            return R.failed("权限分配失败");
        }
    }

    /**
     * 移除角色的权限
     * @param roleId 角色ID
     * @param permissionIds 权限ID列表
     * @return 移除结果
     */
    @Operation(summary = "移除角色的权限")
    @DeleteMapping("/{roleId}/permissions")
    public R<Void> removePermissions(
            @Parameter(description = "角色ID") @PathVariable Long roleId,
            @RequestBody List<Long> permissionIds) {
        boolean success = roleService.removePermissions(roleId, permissionIds);
        if (success) {
            return R.success(null, "权限移除成功");
        } else {
            return R.failed("权限移除失败");
        }
    }

    /**
     * 根据用户ID获取角色列表
     * @param userId 用户ID
     * @return 用户角色列表
     */
    @Operation(summary = "根据用户ID获取角色列表")
    @GetMapping("/user/{userId}")
    public R<List<Role>> getRolesByUserId(@Parameter(description = "用户ID") @PathVariable Long userId) {
        List<Role> roles = roleService.getRolesByUserId(userId);
        return R.success(roles);
    }
}