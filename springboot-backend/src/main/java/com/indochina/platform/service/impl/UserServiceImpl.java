package com.indochina.platform.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.indochina.platform.entity.User;
import com.indochina.platform.mapper.UserMapper;
import com.indochina.platform.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

/**
 * 用户服务实现类
 */
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public User getUserByUsername(String username) {
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getUsername, username);
        return getOne(queryWrapper);
    }

    @Override
    public User getUserByEmail(String email) {
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getEmail, email);
        return getOne(queryWrapper);
    }

    @Override
    public User getUserByPhone(String phone) {
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getPhone, phone);
        return getOne(queryWrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean register(User user) {
        // 检查用户名是否已存在
        if (getUserByUsername(user.getUsername()) != null) {
            return false;
        }
        
        // 检查邮箱是否已存在
        if (StringUtils.hasText(user.getEmail()) && getUserByEmail(user.getEmail()) != null) {
            return false;
        }
        
        // 检查手机号是否已存在
        if (StringUtils.hasText(user.getPhone()) && getUserByPhone(user.getPhone()) != null) {
            return false;
        }
        
        // 加密密码
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        
        // 设置默认值
        if (user.getStatus() == null) {
            user.setStatus(0); // 默认禁用状态，需要管理员审核后启用
        }
        
        return save(user);
    }

    @Override
    public boolean updateStatus(Long userId, Integer status) {
        User user = getById(userId);
        if (user == null) {
            return false;
        }
        
        user.setStatus(status);
        return updateById(user);
    }

    @Override
    public boolean resetPassword(Long userId, String newPassword) {
        User user = getById(userId);
        if (user == null) {
            return false;
        }
        
        user.setPassword(passwordEncoder.encode(newPassword));
        return updateById(user);
    }

    @Override
    public Page<User> pageUsers(Page<User> page, String username, Integer userType, Integer status) {
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        
        // 添加查询条件
        if (StringUtils.hasText(username)) {
            queryWrapper.like(User::getUsername, username);
        }
        if (userType != null) {
            // 将Integer类型的用户类型转换为UserType枚举
            String userTypeEnum = convertIntegerToUserTypeString(userType);
            if (userTypeEnum != null) {
                queryWrapper.eq(User::getUserType, userTypeEnum);
            }
        }
        if (status != null) {
            queryWrapper.eq(User::getStatus, status);
        }
        
        // 按创建时间降序排序
        queryWrapper.orderByDesc(User::getCreateTime);
        
        return page(page, queryWrapper);
    }
    
    /**
     * 将Integer类型的用户类型转换为UserType枚举字符串
     */
    private String convertIntegerToUserTypeString(Integer userType) {
        if (userType == null) {
            return null;
        }
        
        switch (userType) {
            case 0:
                return "admin";
            case 1:
                return "china_university";
            case 2:
                return "indonesia_university";
            case 3:
                return "china_company";
            case 4:
                return "student";
            case 5:
                return "super_admin";
            default:
                return null;
        }
    }
    
    @Override
    public boolean changePassword(String username, String oldPassword, String newPassword) {
        User user = getUserByUsername(username);
        if (user == null) {
            return false;
        }
        
        // 验证旧密码
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            return false;
        }
        
        // 设置新密码
        user.setPassword(passwordEncoder.encode(newPassword));
        return updateById(user);
    }

    @Override
    public boolean lockUser(Long userId) {
        return updateStatus(userId, 0); // 0表示锁定/禁用
    }

    @Override
    public boolean unlockUser(Long userId) {
        return updateStatus(userId, 1); // 1表示解锁/启用
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean batchUpdateStatus(java.util.List<Long> userIds, Integer status) {
        if (userIds == null || userIds.isEmpty()) {
            return false;
        }
        
        try {
            for (Long userId : userIds) {
                updateStatus(userId, status);
            }
            return true;
        } catch (Exception e) {
            throw new RuntimeException("批量更新用户状态失败", e);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean batchDeleteUsers(java.util.List<Long> userIds) {
        if (userIds == null || userIds.isEmpty()) {
            return false;
        }
        
        try {
            return removeBatchByIds(userIds);
        } catch (Exception e) {
            throw new RuntimeException("批量删除用户失败", e);
        }
    }
}