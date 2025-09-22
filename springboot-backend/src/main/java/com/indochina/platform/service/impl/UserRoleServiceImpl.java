package com.indochina.platform.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.indochina.platform.entity.Role;
import com.indochina.platform.entity.User;
import com.indochina.platform.entity.UserRole;
import com.indochina.platform.repository.RoleRepository;
import com.indochina.platform.mapper.UserMapper;
import com.indochina.platform.repository.UserRoleRepository;
import com.indochina.platform.service.UserRoleService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 用户角色关联服务实现类
 *
 * @author system
 * @since 2024-01-01
 */@Slf4j
@Service
@RequiredArgsConstructor
public class UserRoleServiceImpl extends ServiceImpl<UserRoleRepository, UserRole> implements UserRoleService {

    private final UserRoleRepository userRoleRepository;
    private final RoleRepository roleRepository;
    private final UserMapper userMapper;

    @Override
    public Page<UserRole> pageUserRoles(Page<UserRole> page, String username, Long roleId) {
        LambdaQueryWrapper<UserRole> queryWrapper = new LambdaQueryWrapper<>();
        
        // 如果有用户名条件，需要先查询用户ID
        if (StringUtils.hasText(username)) {
            LambdaQueryWrapper<User> userWrapper = new LambdaQueryWrapper<>();
            userWrapper.like(User::getUsername, username);
            List<User> users = userMapper.selectList(userWrapper);
            
            if (users.isEmpty()) {
                // 如果没有找到匹配的用户，返回空结果
                return new Page<>(page.getCurrent(), page.getSize());
            }
            
            List<Long> userIds = users.stream()
                    .map(User::getId)
                    .collect(Collectors.toList());
            queryWrapper.in(UserRole::getUserId, userIds);
        }
        
        // 如果有角色ID条件
        if (roleId != null) {
            queryWrapper.eq(UserRole::getRoleId, roleId);
        }
        
        queryWrapper.orderByDesc(UserRole::getCreateTime);
        
        return this.page(page, queryWrapper);
    }

    @Override
    public List<Role> getRolesByUserId(Long userId) {
        if (userId == null) {
            return List.of();
        }
        
        // 查询用户角色关联
        LambdaQueryWrapper<UserRole> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserRole::getUserId, userId);
        List<UserRole> userRoles = userRoleRepository.selectList(wrapper);
        
        if (userRoles.isEmpty()) {
            return List.of();
        }
        
        // 获取角色ID列表
        List<Long> roleIds = userRoles.stream()
                .map(UserRole::getRoleId)
                .collect(Collectors.toList());
        
        // 查询角色信息
        return roleRepository.selectBatchIds(roleIds);
    }

    @Override
    public List<Long> getUserIdsByRoleId(Long roleId) {
        if (roleId == null) {
            return List.of();
        }
        
        LambdaQueryWrapper<UserRole> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserRole::getRoleId, roleId);
        List<UserRole> userRoles = userRoleRepository.selectList(wrapper);
        
        return userRoles.stream()
                .map(UserRole::getUserId)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean assignRolesToUser(Long userId, List<Long> roleIds) {
        if (userId == null || roleIds == null || roleIds.isEmpty()) {
            return false;
        }
        
        try {
            // 过滤已存在的角色关联
            List<Long> existingRoleIds = getRolesByUserId(userId).stream()
                    .map(Role::getId)
                    .collect(Collectors.toList());
            
            List<Long> newRoleIds = roleIds.stream()
                    .filter(roleId -> !existingRoleIds.contains(roleId))
                    .collect(Collectors.toList());
            
            if (newRoleIds.isEmpty()) {
                return true; // 所有角色都已存在
            }
            
            // 创建新的用户角色关联
            List<UserRole> userRoles = newRoleIds.stream()
                    .map(roleId -> {
                        UserRole userRole = new UserRole();
                        userRole.setUserId(userId);
                        userRole.setRoleId(roleId);
                        userRole.setCreateTime(LocalDateTime.now());
                        return userRole;
                    })
                    .collect(Collectors.toList());
            
            return saveBatch(userRoles);
        } catch (Exception e) {
            throw new RuntimeException("分配用户角色失败", e);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean removeRolesFromUser(Long userId, List<Long> roleIds) {
        if (userId == null || roleIds == null || roleIds.isEmpty()) {
            return false;
        }
        
        try {
            LambdaQueryWrapper<UserRole> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(UserRole::getUserId, userId)
                    .in(UserRole::getRoleId, roleIds);
            
            return userRoleRepository.delete(wrapper) > 0;
        } catch (Exception e) {
            throw new RuntimeException("移除用户角色失败", e);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean removeAllRolesFromUser(Long userId) {
        if (userId == null) {
            return false;
        }
        
        try {
            LambdaQueryWrapper<UserRole> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(UserRole::getUserId, userId);
            
            return userRoleRepository.delete(wrapper) >= 0;
        } catch (Exception e) {
            throw new RuntimeException("移除用户所有角色失败", e);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean removeAllUsersFromRole(Long roleId) {
        if (roleId == null) {
            return false;
        }
        
        try {
            LambdaQueryWrapper<UserRole> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(UserRole::getRoleId, roleId);
            
            return userRoleRepository.delete(wrapper) >= 0;
        } catch (Exception e) {
            throw new RuntimeException("移除角色所有用户关联失败", e);
        }
    }

    @Override
    public boolean hasRole(Long userId, Long roleId) {
        if (userId == null || roleId == null) {
            return false;
        }
        
        LambdaQueryWrapper<UserRole> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserRole::getUserId, userId)
                .eq(UserRole::getRoleId, roleId);
        
        return userRoleRepository.selectCount(wrapper) > 0;
    }

    @Override
    public boolean hasRoleByCode(Long userId, String roleCode) {
        if (userId == null || roleCode == null || roleCode.trim().isEmpty()) {
            return false;
        }
        
        // 先根据角色编码查找角色
        LambdaQueryWrapper<Role> roleWrapper = new LambdaQueryWrapper<>();
        roleWrapper.eq(Role::getRoleCode, roleCode);
        Role role = roleRepository.selectOne(roleWrapper);
        
        if (role == null) {
            return false;
        }
        
        return hasRole(userId, role.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean assignRoleToUsers(List<Long> userIds, Long roleId) {
        if (userIds == null || userIds.isEmpty() || roleId == null) {
            return false;
        }
        
        try {
            // 过滤已存在的用户角色关联
            List<Long> existingUserIds = getUserIdsByRoleId(roleId);
            List<Long> newUserIds = userIds.stream()
                    .filter(userId -> !existingUserIds.contains(userId))
                    .collect(Collectors.toList());
            
            if (newUserIds.isEmpty()) {
                return true; // 所有用户都已拥有该角色
            }
            
            // 创建新的用户角色关联
            List<UserRole> userRoles = newUserIds.stream()
                    .map(userId -> {
                        UserRole userRole = new UserRole();
                        userRole.setUserId(userId);
                        userRole.setRoleId(roleId);
                        userRole.setCreateTime(LocalDateTime.now());
                        return userRole;
                    })
                    .collect(Collectors.toList());
            
            return saveBatch(userRoles);
        } catch (Exception e) {
            throw new RuntimeException("批量分配角色失败", e);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean removeRoleFromUsers(List<Long> userIds, Long roleId) {
        if (userIds == null || userIds.isEmpty() || roleId == null) {
            return false;
        }
        
        try {
            LambdaQueryWrapper<UserRole> wrapper = new LambdaQueryWrapper<>();
            wrapper.in(UserRole::getUserId, userIds)
                    .eq(UserRole::getRoleId, roleId);
            
            return userRoleRepository.delete(wrapper) > 0;
        } catch (Exception e) {
            throw new RuntimeException("批量移除角色失败", e);
        }
    }

    @Override
    public long countUsersByRoleId(Long roleId) {
        if (roleId == null) {
            return 0;
        }
        
        LambdaQueryWrapper<UserRole> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserRole::getRoleId, roleId);
        
        return userRoleRepository.selectCount(wrapper);
    }

    @Override
    public long countRolesByUserId(Long userId) {
        if (userId == null) {
            return 0;
        }
        
        LambdaQueryWrapper<UserRole> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserRole::getUserId, userId);
        
        return userRoleRepository.selectCount(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean syncUserRoles(Long userId, List<Long> roleIds) {
        if (userId == null) {
            return false;
        }
        
        try {
            // 先移除用户的所有角色
            removeAllRolesFromUser(userId);
            
            // 如果有新角色，则分配
            if (roleIds != null && !roleIds.isEmpty()) {
                return assignRolesToUser(userId, roleIds);
            }
            
            return true;
        } catch (Exception e) {
            throw new RuntimeException("同步用户角色失败", e);
        }
    }
}