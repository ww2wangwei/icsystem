package com.indochina.platform.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.indochina.platform.entity.Permission;
import com.indochina.platform.repository.PermissionRepository;
import com.indochina.platform.service.PermissionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 权限服务实现类
 */
@Service
public class PermissionServiceImpl extends ServiceImpl<PermissionRepository, Permission> implements PermissionService {

    @Autowired
    private PermissionRepository permissionRepository;

    @Override
    public IPage<Permission> pagePermissions(Page<Permission> page, String permissionName, Integer permissionType, Integer status) {
        LambdaQueryWrapper<Permission> queryWrapper = new LambdaQueryWrapper<>();
        
        if (StringUtils.hasText(permissionName)) {
            queryWrapper.like(Permission::getPermissionName, permissionName);
        }
        
        if (permissionType != null) {
            queryWrapper.eq(Permission::getPermissionType, permissionType);
        }
        
        if (status != null) {
            queryWrapper.eq(Permission::getStatus, status);
        }
        
        queryWrapper.orderByAsc(Permission::getSortOrder);
        
        return page(page, queryWrapper);
    }

    @Override
    public Permission getByPermissionCode(String permissionCode) {
        return permissionRepository.findByPermissionCode(permissionCode);
    }

    @Override
    public List<Permission> getByPermissionType(Integer permissionType) {
        return permissionRepository.findByPermissionType(permissionType);
    }

    @Override
    public List<Permission> getEnabledPermissions() {
        return permissionRepository.findByStatus(1);
    }

    @Override
    public List<Permission> getByParentId(Long parentId) {
        return permissionRepository.findByParentId(parentId);
    }

    @Override
    public List<Permission> getRootPermissions() {
        return permissionRepository.findRootPermissions();
    }

    @Override
    public List<Permission> buildPermissionTree() {
        // 获取所有启用的权限
        List<Permission> allPermissions = getEnabledPermissions();
        
        // 构建权限树
        return buildTree(allPermissions, 0L);
    }

    /**
     * 递归构建权限树
     * @param permissions 所有权限列表
     * @param parentId 父级ID
     * @return 权限树
     */
    private List<Permission> buildTree(List<Permission> permissions, Long parentId) {
        List<Permission> tree = new ArrayList<>();
        
        for (Permission permission : permissions) {
            Long permissionParentId = permission.getParentId();
            if ((parentId == null && permissionParentId == null) || 
                (parentId != null && parentId.equals(permissionParentId))) {
                
                // 递归查找子权限
                List<Permission> children = buildTree(permissions, permission.getId());
                permission.setChildren(children);
                
                tree.add(permission);
            }
        }
        
        return tree;
    }

    @Override
    public List<Permission> getByRoleId(Long roleId) {
        return permissionRepository.findByRoleId(roleId);
    }

    @Override
    public List<Permission> getByUserId(Long userId) {
        return permissionRepository.findByUserId(userId);
    }

    @Override
    public boolean existsByPermissionCode(String permissionCode, Long excludeId) {
        LambdaQueryWrapper<Permission> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Permission::getPermissionCode, permissionCode);
        if (excludeId != null) {
            queryWrapper.ne(Permission::getId, excludeId);
        }
        return count(queryWrapper) > 0;
    }

    @Override
    public boolean updateStatus(Long id, Integer status) {
        Permission permission = getById(id);
        if (permission == null) {
            return false;
        }
        
        permission.setStatus(status);
        permission.setUpdateTime(LocalDateTime.now());
        
        return updateById(permission);
    }

    @Override
    public Long countByStatus(Integer status) {
        return permissionRepository.countByStatus(status);
    }

    @Override
    public boolean hasPermission(Long userId, String permissionCode) {
        List<Permission> userPermissions = getByUserId(userId);
        return userPermissions.stream()
                .anyMatch(permission -> permissionCode.equals(permission.getPermissionCode()));
    }

    @Override
    public List<String> getUserPermissionCodes(Long userId) {
        List<Permission> userPermissions = getByUserId(userId);
        return userPermissions.stream()
                .map(Permission::getPermissionCode)
                .collect(Collectors.toList());
    }

    @Override
    public boolean validatePermissionHierarchy(Long parentId, Long childId) {
        if (parentId == null || childId == null || parentId.equals(childId)) {
            return false;
        }
        
        // 检查是否存在循环依赖
        return !hasCircularDependency(parentId, childId);
    }

    /**
     * 检查是否存在循环依赖
     * @param parentId 父级ID
     * @param childId 子级ID
     * @return 是否存在循环依赖
     */
    private boolean hasCircularDependency(Long parentId, Long childId) {
        Permission parent = getById(parentId);
        if (parent == null) {
            return false;
        }
        
        // 如果父级的父级是子级，则存在循环依赖
        if (childId.equals(parent.getParentId())) {
            return true;
        }
        
        // 递归检查上级
        if (parent.getParentId() != null) {
            return hasCircularDependency(parent.getParentId(), childId);
        }
        
        return false;
    }

    @Override
    public boolean deleteWithChildren(Long id) {
        // 获取所有子权限
        List<Permission> children = getChildrenRecursively(id);
        
        // 删除所有子权限
        for (Permission child : children) {
            removeById(child.getId());
        }
        
        // 删除自己
        return removeById(id);
    }

    /**
     * 递归获取所有子权限
     * @param parentId 父级ID
     * @return 子权限列表
     */
    private List<Permission> getChildrenRecursively(Long parentId) {
        List<Permission> result = new ArrayList<>();
        List<Permission> directChildren = getByParentId(parentId);
        
        for (Permission child : directChildren) {
            result.add(child);
            // 递归获取子权限的子权限
            result.addAll(getChildrenRecursively(child.getId()));
        }
        
        return result;
    }
}