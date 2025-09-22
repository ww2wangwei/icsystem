package com.indochina.platform.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.indochina.platform.entity.Permission;
import com.indochina.platform.entity.Role;
import com.indochina.platform.entity.RolePermission;
import com.indochina.platform.entity.UserRole;
import com.indochina.platform.repository.PermissionRepository;
import com.indochina.platform.repository.RolePermissionRepository;
import com.indochina.platform.repository.UserRoleRepository;
import com.indochina.platform.service.RolePermissionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 角色权限关联服务实现类
 *
 * @author system
 * @since 2024-01-01
 */
@Service
@RequiredArgsConstructor
public class RolePermissionServiceImpl extends ServiceImpl<RolePermissionRepository, RolePermission> implements RolePermissionService {

    private final RolePermissionRepository rolePermissionRepository;
    private final PermissionRepository permissionRepository;
    private final UserRoleRepository userRoleRepository;

    @Override
    public List<Permission> getPermissionsByRoleId(Long roleId) {
        if (roleId == null) {
            return List.of();
        }
        
        // 查询角色权限关联
        LambdaQueryWrapper<RolePermission> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RolePermission::getRoleId, roleId);
        List<RolePermission> rolePermissions = rolePermissionRepository.selectList(wrapper);
        
        if (rolePermissions.isEmpty()) {
            return List.of();
        }
        
        // 获取权限ID列表
        List<Long> permissionIds = rolePermissions.stream()
                .map(RolePermission::getPermissionId)
                .collect(Collectors.toList());
        
        // 查询权限信息
        return permissionRepository.selectBatchIds(permissionIds);
    }

    @Override
    public List<Long> getRoleIdsByPermissionId(Long permissionId) {
        if (permissionId == null) {
            return List.of();
        }
        
        LambdaQueryWrapper<RolePermission> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RolePermission::getPermissionId, permissionId);
        List<RolePermission> rolePermissions = rolePermissionRepository.selectList(wrapper);
        
        return rolePermissions.stream()
                .map(RolePermission::getRoleId)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean assignPermissionsToRole(Long roleId, List<Long> permissionIds) {
        if (roleId == null || permissionIds == null || permissionIds.isEmpty()) {
            return false;
        }
        
        try {
            // 过滤已存在的权限关联
            List<Long> existingPermissionIds = getPermissionsByRoleId(roleId).stream()
                    .map(Permission::getId)
                    .collect(Collectors.toList());
            
            List<Long> newPermissionIds = permissionIds.stream()
                    .filter(permissionId -> !existingPermissionIds.contains(permissionId))
                    .collect(Collectors.toList());
            
            if (newPermissionIds.isEmpty()) {
                return true; // 所有权限都已存在
            }
            
            // 创建新的角色权限关联
            List<RolePermission> rolePermissions = newPermissionIds.stream()
                    .map(permissionId -> {
                        RolePermission rolePermission = new RolePermission();
                        rolePermission.setRoleId(roleId);
                        rolePermission.setPermissionId(permissionId);
                        rolePermission.setCreateTime(LocalDateTime.now());
                        return rolePermission;
                    })
                    .collect(Collectors.toList());
            
            return saveBatch(rolePermissions);
        } catch (Exception e) {
            throw new RuntimeException("分配角色权限失败", e);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean removePermissionsFromRole(Long roleId, List<Long> permissionIds) {
        if (roleId == null || permissionIds == null || permissionIds.isEmpty()) {
            return false;
        }
        
        try {
            LambdaQueryWrapper<RolePermission> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(RolePermission::getRoleId, roleId)
                    .in(RolePermission::getPermissionId, permissionIds);
            
            return rolePermissionRepository.delete(wrapper) > 0;
        } catch (Exception e) {
            throw new RuntimeException("移除角色权限失败", e);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean removeAllPermissionsFromRole(Long roleId) {
        if (roleId == null) {
            return false;
        }
        
        try {
            LambdaQueryWrapper<RolePermission> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(RolePermission::getRoleId, roleId);
            
            return rolePermissionRepository.delete(wrapper) >= 0;
        } catch (Exception e) {
            throw new RuntimeException("移除角色所有权限失败", e);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean removeAllRolesFromPermission(Long permissionId) {
        if (permissionId == null) {
            return false;
        }
        
        try {
            LambdaQueryWrapper<RolePermission> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(RolePermission::getPermissionId, permissionId);
            
            return rolePermissionRepository.delete(wrapper) >= 0;
        } catch (Exception e) {
            throw new RuntimeException("移除权限所有角色关联失败", e);
        }
    }

    @Override
    public boolean hasPermission(Long roleId, Long permissionId) {
        if (roleId == null || permissionId == null) {
            return false;
        }
        
        LambdaQueryWrapper<RolePermission> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RolePermission::getRoleId, roleId)
                .eq(RolePermission::getPermissionId, permissionId);
        
        return rolePermissionRepository.selectCount(wrapper) > 0;
    }

    @Override
    public boolean hasPermissionByCode(Long roleId, String permissionCode) {
        if (roleId == null || permissionCode == null || permissionCode.trim().isEmpty()) {
            return false;
        }
        
        // 先根据权限编码查找权限
        LambdaQueryWrapper<Permission> permissionWrapper = new LambdaQueryWrapper<>();
        permissionWrapper.eq(Permission::getPermissionCode, permissionCode);
        Permission permission = permissionRepository.selectOne(permissionWrapper);
        
        if (permission == null) {
            return false;
        }
        
        return hasPermission(roleId, permission.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean assignPermissionToRoles(List<Long> roleIds, Long permissionId) {
        if (roleIds == null || roleIds.isEmpty() || permissionId == null) {
            return false;
        }
        
        try {
            // 过滤已存在的角色权限关联
            List<Long> existingRoleIds = getRoleIdsByPermissionId(permissionId);
            List<Long> newRoleIds = roleIds.stream()
                    .filter(roleId -> !existingRoleIds.contains(roleId))
                    .collect(Collectors.toList());
            
            if (newRoleIds.isEmpty()) {
                return true; // 所有角色都已拥有该权限
            }
            
            // 创建新的角色权限关联
            List<RolePermission> rolePermissions = newRoleIds.stream()
                    .map(roleId -> {
                        RolePermission rolePermission = new RolePermission();
                        rolePermission.setRoleId(roleId);
                        rolePermission.setPermissionId(permissionId);
                        rolePermission.setCreateTime(LocalDateTime.now());
                        return rolePermission;
                    })
                    .collect(Collectors.toList());
            
            return saveBatch(rolePermissions);
        } catch (Exception e) {
            throw new RuntimeException("批量分配权限失败", e);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean removePermissionFromRoles(List<Long> roleIds, Long permissionId) {
        if (roleIds == null || roleIds.isEmpty() || permissionId == null) {
            return false;
        }
        
        try {
            LambdaQueryWrapper<RolePermission> wrapper = new LambdaQueryWrapper<>();
            wrapper.in(RolePermission::getRoleId, roleIds)
                    .eq(RolePermission::getPermissionId, permissionId);
            
            return rolePermissionRepository.delete(wrapper) > 0;
        } catch (Exception e) {
            throw new RuntimeException("批量移除权限失败", e);
        }
    }

    @Override
    public long countRolesByPermissionId(Long permissionId) {
        if (permissionId == null) {
            return 0;
        }
        
        LambdaQueryWrapper<RolePermission> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RolePermission::getPermissionId, permissionId);
        
        return rolePermissionRepository.selectCount(wrapper);
    }

    @Override
    public long countPermissionsByRoleId(Long roleId) {
        if (roleId == null) {
            return 0;
        }
        
        LambdaQueryWrapper<RolePermission> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RolePermission::getRoleId, roleId);
        
        return rolePermissionRepository.selectCount(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean syncRolePermissions(Long roleId, List<Long> permissionIds) {
        if (roleId == null) {
            return false;
        }
        
        try {
            // 先移除角色的所有权限
            removeAllPermissionsFromRole(roleId);
            
            // 如果有新权限，则分配
            if (permissionIds != null && !permissionIds.isEmpty()) {
                return assignPermissionsToRole(roleId, permissionIds);
            }
            
            return true;
        } catch (Exception e) {
            throw new RuntimeException("同步角色权限失败", e);
        }
    }

    @Override
    public List<Permission> getPermissionsByUserId(Long userId) {
        if (userId == null) {
            return List.of();
        }
        
        // 查询用户的角色
        LambdaQueryWrapper<UserRole> userRoleWrapper = new LambdaQueryWrapper<>();
        userRoleWrapper.eq(UserRole::getUserId, userId);
        List<UserRole> userRoles = userRoleRepository.selectList(userRoleWrapper);
        
        if (userRoles.isEmpty()) {
            return List.of();
        }
        
        // 获取角色ID列表
        List<Long> roleIds = userRoles.stream()
                .map(UserRole::getRoleId)
                .collect(Collectors.toList());
        
        // 查询角色权限关联
        LambdaQueryWrapper<RolePermission> rolePermissionWrapper = new LambdaQueryWrapper<>();
        rolePermissionWrapper.in(RolePermission::getRoleId, roleIds);
        List<RolePermission> rolePermissions = rolePermissionRepository.selectList(rolePermissionWrapper);
        
        if (rolePermissions.isEmpty()) {
            return List.of();
        }
        
        // 获取权限ID列表（去重）
        Set<Long> permissionIdSet = rolePermissions.stream()
                .map(RolePermission::getPermissionId)
                .collect(Collectors.toSet());
        
        // 查询权限信息
        return permissionRepository.selectBatchIds(new ArrayList<>(permissionIdSet));
    }

    @Override
    public boolean userHasPermission(Long userId, String permissionCode) {
        if (userId == null || permissionCode == null || permissionCode.trim().isEmpty()) {
            return false;
        }
        
        List<Permission> permissions = getPermissionsByUserId(userId);
        return permissions.stream()
                .anyMatch(permission -> permissionCode.equals(permission.getPermissionCode()));
    }

    @Override
    public List<Permission> getRolePermissionTree(Long roleId) {
        List<Permission> permissions = getPermissionsByRoleId(roleId);
        return buildPermissionTree(permissions);
    }

    @Override
    public Map<String, Boolean> batchCheckPermissions(Long roleId, List<String> permissionCodes) {
        Map<String, Boolean> result = new HashMap<>();
        
        if (roleId == null || permissionCodes == null || permissionCodes.isEmpty()) {
            return result;
        }
        
        List<Permission> rolePermissions = getPermissionsByRoleId(roleId);
        Set<String> rolePermissionCodes = rolePermissions.stream()
                .map(Permission::getPermissionCode)
                .collect(Collectors.toSet());
        
        for (String permissionCode : permissionCodes) {
            result.put(permissionCode, rolePermissionCodes.contains(permissionCode));
        }
        
        return result;
    }

    /**
     * 构建权限树
     *
     * @param permissions 权限列表
     * @return 权限树
     */
    private List<Permission> buildPermissionTree(List<Permission> permissions) {
        if (permissions == null || permissions.isEmpty()) {
            return List.of();
        }
        
        // 按父ID分组
        Map<Long, List<Permission>> permissionMap = permissions.stream()
                .collect(Collectors.groupingBy(permission -> 
                    permission.getParentId() == null ? 0L : permission.getParentId()));
        
        // 构建树结构
        List<Permission> rootPermissions = permissionMap.getOrDefault(0L, List.of());
        for (Permission permission : rootPermissions) {
            buildChildren(permission, permissionMap);
        }
        
        return rootPermissions;
    }

    /**
     * 递归构建子权限
     *
     * @param parent 父权限
     * @param permissionMap 权限映射
     */
    private void buildChildren(Permission parent, Map<Long, List<Permission>> permissionMap) {
        List<Permission> children = permissionMap.get(parent.getId());
        if (children != null && !children.isEmpty()) {
            parent.setChildren(children);
            for (Permission child : children) {
                buildChildren(child, permissionMap);
            }
        }
    }
}