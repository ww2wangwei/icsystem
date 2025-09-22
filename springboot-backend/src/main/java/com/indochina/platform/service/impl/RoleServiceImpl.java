package com.indochina.platform.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.indochina.platform.entity.Permission;
import com.indochina.platform.entity.Role;
import com.indochina.platform.entity.RolePermission;
import com.indochina.platform.repository.PermissionRepository;
import com.indochina.platform.repository.RolePermissionRepository;
import com.indochina.platform.repository.RoleRepository;
import com.indochina.platform.repository.UserRoleRepository;
import com.indochina.platform.service.RoleService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 角色服务实现类
 * 提供角色管理的核心业务逻辑实现
 *
 * @author system
 * @since 2024-01-15
 */
@Slf4j
@Service
public class RoleServiceImpl extends ServiceImpl<RoleRepository, Role> implements RoleService {

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private UserRoleRepository userRoleRepository;

    @Autowired
    private RolePermissionRepository rolePermissionRepository;

    @Autowired
    private PermissionRepository permissionRepository;

    @Override
    public Role getRoleByCode(String roleCode) {
        if (!StringUtils.hasText(roleCode)) {
            return null;
        }
        return roleRepository.findByRoleCode(roleCode);
    }

    @Override
    public Role getRoleByName(String roleName) {
        if (!StringUtils.hasText(roleName)) {
            return null;
        }
        return roleRepository.findByRoleName(roleName);
    }

    @Override
    public Page<Role> pageRoles(Page<Role> page, String roleName, Integer status) {
        LambdaQueryWrapper<Role> queryWrapper = new LambdaQueryWrapper<>();
        
        if (StringUtils.hasText(roleName)) {
            queryWrapper.like(Role::getRoleName, roleName);
        }
        
        if (status != null) {
            queryWrapper.eq(Role::getStatus, status);
        }
        
        queryWrapper.orderByDesc(Role::getCreateTime);
        
        return this.page(page, queryWrapper);
    }

    @Override
    public Page<Role> getRoleList(Page<Role> page, String roleName, String roleCode, Integer status) {
        LambdaQueryWrapper<Role> queryWrapper = new LambdaQueryWrapper<>();
        
        if (StringUtils.hasText(roleName)) {
            queryWrapper.like(Role::getRoleName, roleName);
        }
        
        if (StringUtils.hasText(roleCode)) {
            queryWrapper.like(Role::getRoleCode, roleCode);
        }
        
        if (status != null) {
            queryWrapper.eq(Role::getStatus, status);
        }
        
        queryWrapper.orderByDesc(Role::getCreateTime);
        
        return this.page(page, queryWrapper);
    }

    @Override
    public List<Role> getRolesByUserId(Long userId) {
        if (userId == null) {
            return new ArrayList<>();
        }
        return roleRepository.findByUserId(userId);
    }

    @Override
    public List<Role> getEnabledRoles() {
        LambdaQueryWrapper<Role> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Role::getStatus, 1);
        queryWrapper.orderBy(true, true, Role::getSortOrder, Role::getCreateTime);
        return this.list(queryWrapper);
    }

    @Override
    public List<Role> getActiveRoles() {
        return getEnabledRoles();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean createRole(Role role) {
        try {
            // 检查角色编码是否已存在
            if (isRoleCodeExists(role.getRoleCode(), null)) {
                log.warn("角色编码已存在: {}", role.getRoleCode());
                return false;
            }
            
            // 检查角色名称是否已存在
            if (isRoleNameExists(role.getRoleName(), null)) {
                log.warn("角色名称已存在: {}", role.getRoleName());
                return false;
            }
            
            role.setCreateTime(LocalDateTime.now());
            role.setUpdateTime(LocalDateTime.now());
            
            if (role.getStatus() == null) {
                role.setStatus(1); // 默认启用
            }
            
            return this.save(role);
        } catch (Exception e) {
            log.error("创建角色失败", e);
            return false;
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateRole(Role role) {
        try {
            // 检查角色编码是否已存在（排除当前角色）
            if (isRoleCodeExists(role.getRoleCode(), role.getId())) {
                log.warn("角色编码已存在: {}", role.getRoleCode());
                return false;
            }
            
            // 检查角色名称是否已存在（排除当前角色）
            if (isRoleNameExists(role.getRoleName(), role.getId())) {
                log.warn("角色名称已存在: {}", role.getRoleName());
                return false;
            }
            
            role.setUpdateTime(LocalDateTime.now());
            return this.updateById(role);
        } catch (Exception e) {
            log.error("更新角色失败", e);
            return false;
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteRole(Long roleId) {
        try {
            if (roleId == null) {
                return false;
            }
            
            // 检查角色是否可以删除
            if (!canDelete(roleId)) {
                log.warn("角色正在使用中，无法删除: {}", roleId);
                return false;
            }
            
            // 删除角色权限关联
            rolePermissionRepository.deleteByRoleId(roleId);
            
            // 删除角色
            return this.removeById(roleId);
        } catch (Exception e) {
            log.error("删除角色失败", e);
            return false;
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteRoles(List<Long> roleIds) {
        try {
            if (roleIds == null || roleIds.isEmpty()) {
                return false;
            }
            
            // 检查所有角色是否可以删除
            for (Long roleId : roleIds) {
                if (!canDelete(roleId)) {
                    log.warn("角色正在使用中，无法删除: {}", roleId);
                    return false;
                }
            }
            
            // 删除角色权限关联
            for (Long roleId : roleIds) {
                rolePermissionRepository.deleteByRoleId(roleId);
            }
            
            // 批量删除角色
            return this.removeByIds(roleIds);
        } catch (Exception e) {
            log.error("批量删除角色失败", e);
            return false;
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateRoleStatus(Long roleId, Integer status) {
        try {
            if (roleId == null || status == null) {
                return false;
            }
            
            Role role = new Role();
            role.setId(roleId);
            role.setStatus(status);
            role.setUpdateTime(LocalDateTime.now());
            
            return this.updateById(role);
        } catch (Exception e) {
            log.error("更新角色状态失败", e);
            return false;
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean assignPermissions(Long roleId, List<Long> permissionIds) {
        try {
            if (roleId == null || permissionIds == null) {
                return false;
            }
            
            // 先删除原有的权限关联
            rolePermissionRepository.deleteByRoleId(roleId);
            
            // 添加新的权限关联
            if (!permissionIds.isEmpty()) {
                // 使用Repository的batchInsert方法
                rolePermissionRepository.batchInsert(roleId, permissionIds, 1L); // 假设创建者ID为1
            }
            
            return true;
        } catch (Exception e) {
            log.error("分配角色权限失败", e);
            return false;
        }
    }

    @Override
    public List<Permission> getRolePermissions(Long roleId) {
        if (roleId == null) {
            return new ArrayList<>();
        }
        return permissionRepository.findByRoleId(roleId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean removePermissions(Long roleId, List<Long> permissionIds) {
        try {
            if (roleId == null || permissionIds == null || permissionIds.isEmpty()) {
                return false;
            }
            
            rolePermissionRepository.batchDeleteByRoleIdAndPermissionIds(roleId, permissionIds);
            return true;
        } catch (Exception e) {
            log.error("移除角色权限失败", e);
            return false;
        }
    }

    @Override
    public boolean existsByRoleCode(String roleCode, Long excludeId) {
        return isRoleCodeExists(roleCode, excludeId);
    }

    @Override
    public boolean isRoleCodeExists(String roleCode, Long excludeId) {
        if (!StringUtils.hasText(roleCode)) {
            return false;
        }
        
        LambdaQueryWrapper<Role> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Role::getRoleCode, roleCode);
        
        if (excludeId != null) {
            queryWrapper.ne(Role::getId, excludeId);
        }
        
        return this.count(queryWrapper) > 0;
    }

    @Override
    public boolean isRoleNameExists(String roleName, Long excludeId) {
        if (!StringUtils.hasText(roleName)) {
            return false;
        }
        
        LambdaQueryWrapper<Role> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Role::getRoleName, roleName);
        
        if (excludeId != null) {
            queryWrapper.ne(Role::getId, excludeId);
        }
        
        return this.count(queryWrapper) > 0;
    }

    @Override
    public boolean canDelete(Long roleId) {
        if (roleId == null) {
            return false;
        }
        
        // 检查是否有用户使用该角色
        long userCount = userRoleRepository.countUsersByRoleId(roleId);
        return userCount == 0;
    }

    @Override
    public long countRoles(Integer status) {
        LambdaQueryWrapper<Role> queryWrapper = new LambdaQueryWrapper<>();
        
        if (status != null) {
            queryWrapper.eq(Role::getStatus, status);
        }
        
        return this.count(queryWrapper);
    }
}