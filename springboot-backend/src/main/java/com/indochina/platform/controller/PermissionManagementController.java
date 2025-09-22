package com.indochina.platform.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.indochina.platform.common.R;
import com.indochina.platform.entity.Permission;
import com.indochina.platform.service.PermissionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

/**
 * 权限管理控制器
 */
@RestController
@RequestMapping("/api/permission-management")
@Tag(name = "权限管理", description = "权限管理相关接口")
@PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN')")
public class PermissionManagementController {

    @Autowired
    private PermissionService permissionService;

    /**
     * 权限管理首页信息
     */
    @GetMapping
    @Operation(summary = "获取权限管理首页信息")
    public R<String> getPermissionManagementInfo() {
        return R.success("权限管理系统运行正常", "欢迎使用权限管理系统");
    }

    /**
     * 分页查询权限列表
     */
    @GetMapping("/page")
    @Operation(summary = "分页查询权限列表")
    public R<IPage<Permission>> getPermissionPage(
            @Parameter(description = "当前页码") @RequestParam(defaultValue = "1") Long current,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") Long size,
            @Parameter(description = "权限名称") @RequestParam(required = false) String permissionName,
            @Parameter(description = "权限类型") @RequestParam(required = false) Integer permissionType,
            @Parameter(description = "状态") @RequestParam(required = false) Integer status) {
        
        Page<Permission> page = new Page<>(current, size);
        IPage<Permission> result = permissionService.pagePermissions(page, permissionName, permissionType, status);
        
        return R.success(result);
    }

    /**
     * 获取权限树
     */
    @GetMapping("/tree")
    @Operation(summary = "获取权限树")
    public R<List<Permission>> getPermissionTree() {
        List<Permission> tree = permissionService.buildPermissionTree();
        return R.success(tree);
    }

    /**
     * 获取所有启用的权限
     */
    @GetMapping("/enabled")
    @Operation(summary = "获取所有启用的权限")
    public R<List<Permission>> getEnabledPermissions() {
        List<Permission> permissions = permissionService.getEnabledPermissions();
        return R.success(permissions);
    }

    /**
     * 根据权限类型查询权限列表
     */
    @GetMapping("/type/{permissionType}")
    @Operation(summary = "根据权限类型查询权限列表")
    public R<List<Permission>> getPermissionsByType(
            @Parameter(description = "权限类型") @PathVariable Integer permissionType) {
        List<Permission> permissions = permissionService.getByPermissionType(permissionType);
        return R.success(permissions);
    }

    /**
     * 根据父级ID查询子权限列表
     */
    @GetMapping("/children/{parentId}")
    @Operation(summary = "根据父级ID查询子权限列表")
    public R<List<Permission>> getPermissionsByParentId(
            @Parameter(description = "父级权限ID") @PathVariable Long parentId) {
        List<Permission> permissions = permissionService.getByParentId(parentId);
        return R.success(permissions);
    }

    /**
     * 获取根权限列表
     */
    @GetMapping("/root")
    @Operation(summary = "获取根权限列表")
    public R<List<Permission>> getRootPermissions() {
        List<Permission> permissions = permissionService.getRootPermissions();
        return R.success(permissions);
    }

    /**
     * 根据ID查询权限详情
     */
    @GetMapping("/{id}")
    @Operation(summary = "根据ID查询权限详情")
    public R<Permission> getPermissionById(
            @Parameter(description = "权限ID") @PathVariable Long id) {
        Permission permission = permissionService.getById(id);
        if (permission == null) {
            return R.failed("权限不存在");
        }
        return R.success(permission);
    }

    /**
     * 添加权限
     */
    @PostMapping
    @Operation(summary = "添加权限")
    public R<Permission> addPermission(@Valid @RequestBody Permission permission) {
        // 检查权限编码是否已存在
        if (permissionService.existsByPermissionCode(permission.getPermissionCode(), null)) {
            return R.failed("权限编码已存在");
        }
        
        // 验证权限层级关系
        if (permission.getParentId() != null && permission.getParentId() > 0) {
            if (!permissionService.validatePermissionHierarchy(permission.getParentId(), permission.getId())) {
                return R.failed("权限层级关系不正确");
            }
        }
        
        // 设置默认值
        if (permission.getStatus() == null) {
            permission.setStatus(1);
        }
        if (permission.getSortOrder() == null) {
            permission.setSortOrder(0);
        }
        
        boolean result = permissionService.save(permission);
        if (result) {
            return R.success(permission, "权限添加成功");
        } else {
            return R.failed("权限添加失败");
        }
    }

    /**
     * 更新权限
     */
    @PutMapping("/{id}")
    @Operation(summary = "更新权限")
    public R<Permission> updatePermission(
            @Parameter(description = "权限ID") @PathVariable Long id,
            @Valid @RequestBody Permission permission) {
        
        // 检查权限是否存在
        Permission existingPermission = permissionService.getById(id);
        if (existingPermission == null) {
            return R.failed("权限不存在");
        }
        
        // 检查权限编码是否已存在（排除自己）
        if (permissionService.existsByPermissionCode(permission.getPermissionCode(), id)) {
            return R.failed("权限编码已存在");
        }
        
        // 验证权限层级关系
        if (permission.getParentId() != null && permission.getParentId() > 0) {
            if (!permissionService.validatePermissionHierarchy(permission.getParentId(), id)) {
                return R.failed("权限层级关系不正确，不能设置自己或子权限为父级");
            }
        }
        
        permission.setId(id);
        boolean result = permissionService.updateById(permission);
        if (result) {
            return R.success(permission, "权限更新成功");
        } else {
            return R.failed("权限更新失败");
        }
    }

    /**
     * 删除权限
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "删除权限")
    public R<Void> deletePermission(
            @Parameter(description = "权限ID") @PathVariable Long id) {
        
        // 检查权限是否存在
        Permission permission = permissionService.getById(id);
        if (permission == null) {
            return R.failed("权限不存在");
        }
        
        // 检查是否有子权限
        List<Permission> children = permissionService.getByParentId(id);
        if (!children.isEmpty()) {
            return R.failed("该权限下还有子权限，请先删除子权限");
        }
        
        boolean result = permissionService.removeById(id);
        if (result) {
            return R.success(null, "权限删除成功");
        } else {
            return R.failed("权限删除失败");
        }
    }

    /**
     * 删除权限及其子权限
     */
    @DeleteMapping("/cascade/{id}")
    @Operation(summary = "删除权限及其子权限")
    public R<Void> deletePermissionWithChildren(
            @Parameter(description = "权限ID") @PathVariable Long id) {
        
        // 检查权限是否存在
        Permission permission = permissionService.getById(id);
        if (permission == null) {
            return R.failed("权限不存在");
        }
        
        boolean result = permissionService.deleteWithChildren(id);
        if (result) {
            return R.success(null, "权限及其子权限删除成功");
        } else {
            return R.failed("权限删除失败");
        }
    }

    /**
     * 更新权限状态
     */
    @PutMapping("/{id}/status")
    @Operation(summary = "更新权限状态")
    public R<Void> updatePermissionStatus(
            @Parameter(description = "权限ID") @PathVariable Long id,
            @Parameter(description = "状态") @RequestParam Integer status) {
        
        boolean result = permissionService.updateStatus(id, status);
        if (result) {
            return R.success(null, "权限状态更新成功");
        } else {
            return R.failed("权限状态更新失败");
        }
    }

    /**
     * 检查权限编码是否存在
     */
    @GetMapping("/check-code")
    @Operation(summary = "检查权限编码是否存在")
    public R<Boolean> checkPermissionCode(
            @Parameter(description = "权限编码") @RequestParam String permissionCode,
            @Parameter(description = "排除的权限ID") @RequestParam(required = false) Long excludeId) {
        
        boolean exists = permissionService.existsByPermissionCode(permissionCode, excludeId);
        return R.success(exists);
    }

    /**
     * 统计权限数量
     */
    @GetMapping("/count")
    @Operation(summary = "统计权限数量")
    public R<Long> countPermissions(
            @Parameter(description = "状态") @RequestParam(required = false) Integer status) {
        
        Long count = permissionService.countByStatus(status);
        return R.success(count);
    }

    /**
     * 根据用户ID查询权限列表
     */
    @GetMapping("/user/{userId}")
    @Operation(summary = "根据用户ID查询权限列表")
    public R<List<Permission>> getPermissionsByUserId(
            @Parameter(description = "用户ID") @PathVariable Long userId) {
        List<Permission> permissions = permissionService.getByUserId(userId);
        return R.success(permissions);
    }

    /**
     * 根据角色ID查询权限列表
     */
    @GetMapping("/role/{roleId}")
    @Operation(summary = "根据角色ID查询权限列表")
    public R<List<Permission>> getPermissionsByRoleId(
            @Parameter(description = "角色ID") @PathVariable Long roleId) {
        List<Permission> permissions = permissionService.getByRoleId(roleId);
        return R.success(permissions);
    }

    /**
     * 检查用户是否拥有指定权限
     */
    @GetMapping("/check-user-permission")
    @Operation(summary = "检查用户是否拥有指定权限")
    public R<Boolean> checkUserPermission(
            @Parameter(description = "用户ID") @RequestParam Long userId,
            @Parameter(description = "权限编码") @RequestParam String permissionCode) {
        
        boolean hasPermission = permissionService.hasPermission(userId, permissionCode);
        return R.success(hasPermission);
    }

    /**
     * 获取用户权限编码列表
     */
    @GetMapping("/user-permission-codes/{userId}")
    @Operation(summary = "获取用户权限编码列表")
    public R<List<String>> getUserPermissionCodes(
            @Parameter(description = "用户ID") @PathVariable Long userId) {
        List<String> permissionCodes = permissionService.getUserPermissionCodes(userId);
        return R.success(permissionCodes);
    }
}