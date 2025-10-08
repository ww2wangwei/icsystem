package com.indochina.platform.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.indochina.platform.common.R;
import com.indochina.platform.entity.User;
import com.indochina.platform.enums.UserType;
import com.indochina.platform.service.UserService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 用户管理控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private UserService userService;

    /**
     * 分页查询用户列表
     * @param current 当前页码
     * @param size 每页大小
     * @param username 用户名（可选）
     * @param userType 用户类型（可选）
     * @param status 状态（可选）
     * @return 分页结果
     */
    @GetMapping("/page")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN')")
    public R<Page<User>> getUserPage(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String userType,
            @RequestParam(required = false) Integer status) {
        
        Page<User> page = new Page<>(current, size);
        // 将字符串userType转换为Integer以兼容现有的service方法
        Integer userTypeInt = convertUserTypeStringToInteger(userType);
        Page<User> result = userService.pageUsers(page, username, userTypeInt, status);
        
        // 清除敏感信息
        result.getRecords().forEach(user -> user.setPassword(null));
        
        return R.success(result);
    }

    /**
     * 获取所有用户列表
     * @return 用户列表
     */
    @GetMapping("/list")
    public R<List<User>> getUserList() {
        List<User> users = userService.list();
        // 清除敏感信息
        users.forEach(user -> user.setPassword(null));
        return R.success(users);
    }

    /**
     * 根据ID获取用户详情
     * @param id 用户ID
     * @return 用户详情
     */
    @GetMapping("/{id}")
    public R<User> getUserById(@PathVariable Long id) {
        User user = userService.getById(id);
        if (user == null) {
            return R.failed("用户不存在");
        }
        
        // 清除敏感信息
        user.setPassword(null);
        return R.success(user);
    }

    /**
     * 添加用户
     * @param request 用户信息
     * @return 添加结果
     */
    @PostMapping
    public R<User> addUser(@Valid @RequestBody AddUserRequest request) {
        // 检查用户名是否已存在
        if (userService.getUserByUsername(request.getUsername()) != null) {
            return R.failed("用户名已存在");
        }
        
        // 创建用户对象
        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(request.getPassword());
        user.setRealName(request.getRealName());
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());
        user.setAvatarUrl(request.getAvatarUrl());
        // 将字符串userType转换为Integer，再转换为UserType枚举
        Integer userTypeInt = convertUserTypeStringToInteger(request.getUserType());
        user.setUserType(convertIntegerToUserType(userTypeInt));
        user.setStatus(request.getStatus() != null ? request.getStatus() : 1);
        
        boolean result = userService.register(user);
        if (result) {
            // 清除敏感信息后返回
            user.setPassword(null);
            return R.success(user, "用户添加成功");
        } else {
            return R.failed("用户添加失败");
        }
    }

    /**
     * 更新用户信息
     * @param id 用户ID
     * @param request 更新请求
     * @return 更新结果
     */
    @PutMapping("/{id}")
    public R<User> updateUser(@PathVariable Long id, @Valid @RequestBody UpdateUserRequest request) {
        User user = userService.getById(id);
        if (user == null) {
            return R.failed("用户不存在");
        }
        
        // 检查用户名是否被其他用户使用
        if (StringUtils.hasText(request.getUsername()) && !request.getUsername().equals(user.getUsername())) {
            User existingUser = userService.getUserByUsername(request.getUsername());
            if (existingUser != null && !existingUser.getId().equals(id)) {
                return R.failed("用户名已被使用");
            }
            user.setUsername(request.getUsername());
        }
        
        // 更新其他字段
        if (StringUtils.hasText(request.getRealName())) {
            user.setRealName(request.getRealName());
        }
        if (StringUtils.hasText(request.getEmail())) {
            user.setEmail(request.getEmail());
        }
        if (StringUtils.hasText(request.getPhone())) {
            user.setPhone(request.getPhone());
        }
        if (StringUtils.hasText(request.getAvatarUrl())) {
            user.setAvatarUrl(request.getAvatarUrl());
        }
        if (request.getUserType() != null) {
            // 将字符串userType转换为UserType枚举
            UserType userTypeEnum = UserType.valueOf(request.getUserType().toUpperCase());
            user.setUserType(userTypeEnum);
        }
        if (request.getStatus() != null) {
            user.setStatus(request.getStatus());
        }
        
        boolean result = userService.updateById(user);
        if (result) {
            // 清除敏感信息后返回
            user.setPassword(null);
            return R.success(user, "用户更新成功");
        } else {
            return R.failed("用户更新失败");
        }
    }

    /**
     * 删除用户（软删除）
     * @param id 用户ID
     * @return 删除结果
     */
    @DeleteMapping("/{id}")
    public R<Void> deleteUser(@PathVariable Long id) {
        try {
            // 检查是否为当前登录用户
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String currentUsername = authentication.getName();
            User currentUser = userService.getUserByUsername(currentUsername);
            
            if (currentUser != null && currentUser.getId().equals(id)) {
                return R.failed("不能删除当前登录用户");
            }
            
            // 先检查用户是否存在（包括已删除的用户）
            User user = userService.getById(id);
            if (user == null) {
                return R.failed("用户不存在");
            }
            
            // 执行软删除
            boolean result = userService.removeById(id);
            if (result) {
                return R.success(null, "用户删除成功");
            } else {
                return R.failed("用户删除失败");
            }
        } catch (Exception e) {
            log.error("删除用户失败，用户ID: {}, 错误信息: {}", id, e.getMessage(), e);
            return R.failed("删除用户时发生错误: " + e.getMessage());
        }
    }

    /**
     * 更新用户状态
     * @param id 用户ID
     * @param request 状态更新请求
     * @return 更新结果
     */
    @PutMapping("/{id}/status")
    public R<Void> updateUserStatus(@PathVariable Long id, @Valid @RequestBody UpdateStatusRequest request) {
        // 检查是否为当前登录用户
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String currentUsername = authentication.getName();
        User currentUser = userService.getUserByUsername(currentUsername);
        
        if (currentUser != null && currentUser.getId().equals(id)) {
            return R.failed("不能修改当前登录用户的状态");
        }
        
        boolean result = userService.updateStatus(id, request.getStatus());
        if (result) {
            String statusText = request.getStatus() == 1 ? "启用" : "禁用";
            return R.success(null, "用户" + statusText + "成功");
        } else {
            return R.failed("用户状态更新失败");
        }
    }

    /**
     * 重置用户密码
     * @param id 用户ID
     * @param request 密码重置请求
     * @return 重置结果
     */
    @PutMapping("/{id}/password")
    public R<Void> resetUserPassword(@PathVariable Long id, @Valid @RequestBody ResetPasswordRequest request) {
        boolean result = userService.resetPassword(id, request.getNewPassword());
        if (result) {
            return R.success(null, "密码重置成功");
        } else {
            return R.failed("密码重置失败");
        }
    }

    /**
     * 将Integer类型的用户类型转换为UserType枚举
     */
    private UserType convertIntegerToUserType(Integer userType) {
        if (userType == null) {
            return UserType.STUDENT; // 默认为学生
        }
        
        switch (userType) {
            case 0:
                return UserType.ADMIN;
            case 1:
                return UserType.CHINA_UNIVERSITY;
            case 2:
                return UserType.INDONESIA_UNIVERSITY;
            case 3:
                return UserType.CHINA_COMPANY;
            case 4:
                return UserType.STUDENT;
            default:
                return UserType.STUDENT;
        }
    }
    
    /**
     * 将字符串类型的用户类型转换为Integer
     */
    private Integer convertUserTypeStringToInteger(String userType) {
        if (userType == null || userType.trim().isEmpty()) {
            return null;
        }
        
        switch (userType.toLowerCase()) {
            case "admin":
            case "super_admin":
                return 0;
            case "china_university":
                return 1;
            case "indonesia_university":
                return 2;
            case "china_company":
                return 3;
            case "student":
                return 4;
            default:
                return null;
        }
    }

    /**
     * 添加用户请求参数
     */
    @Data
    static class AddUserRequest {
        @NotBlank(message = "用户名不能为空")
        @Pattern(regexp = "^[a-zA-Z0-9_]{4,16}$", message = "用户名必须为4-16位字母、数字或下划线")
        private String username;
        
        @NotBlank(message = "密码不能为空")
        @Pattern(regexp = "^.{6,20}$", message = "密码长度必须为6-20位")
        private String password;
        
        @NotBlank(message = "真实姓名不能为空")
        private String realName;
        
        private String email;
        private String phone;
        private String avatarUrl;
        
        @NotBlank(message = "用户类型不能为空")
        private String userType;  // 修改为String类型以匹配前端
        
        private Integer status;
    }

    /**
     * 更新用户请求参数
     */
    @Data
    static class UpdateUserRequest {
        @Pattern(regexp = "^[a-zA-Z0-9_]{4,16}$", message = "用户名必须为4-16位字母、数字或下划线")
        private String username;
        
        private String realName;
        private String email;
        private String phone;
        private String avatarUrl;
        private String userType;  // 修改为String类型以匹配前端
        private Integer status;
    }

    /**
     * 状态更新请求参数
     */
    @Data
    static class UpdateStatusRequest {
        @NotNull(message = "状态不能为空")
        private Integer status;
    }

    /**
     * 批量更新用户状态
     * @param request 批量状态更新请求
     * @return 更新结果
     */
    @PutMapping("/batch/status")
    public R<Void> batchUpdateStatus(@Valid @RequestBody BatchUpdateStatusRequest request) {
        // 检查是否包含当前登录用户
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String currentUsername = authentication.getName();
        User currentUser = userService.getUserByUsername(currentUsername);
        
        if (currentUser != null && request.getUserIds().contains(currentUser.getId())) {
            return R.failed("不能修改当前登录用户的状态");
        }
        
        // 批量更新状态
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.in(User::getId, request.getUserIds());
        
        User updateUser = new User();
        updateUser.setStatus(request.getStatus());
        
        boolean result = userService.update(updateUser, queryWrapper);
        if (result) {
            String statusText = request.getStatus() == 1 ? "启用" : "禁用";
            return R.success(null, "批量" + statusText + "用户成功");
        } else {
            return R.failed("批量更新用户状态失败");
        }
    }
    
    /**
     * 批量删除用户
     * @param request 批量删除请求
     * @return 删除结果
     */
    @DeleteMapping("/batch")
    public R<Void> batchDeleteUsers(@Valid @RequestBody BatchDeleteRequest request) {
        // 检查是否包含当前登录用户
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String currentUsername = authentication.getName();
        User currentUser = userService.getUserByUsername(currentUsername);
        
        if (currentUser != null && request.getUserIds().contains(currentUser.getId())) {
            return R.failed("不能删除当前登录用户");
        }
        
        boolean result = userService.removeByIds(request.getUserIds());
        if (result) {
            return R.success(null, "批量删除用户成功");
        } else {
            return R.failed("批量删除用户失败");
        }
    }
    
    /**
     * 锁定用户（设置状态为禁用）
     * @param id 用户ID
     * @return 锁定结果
     */
    @PutMapping("/{id}/lock")
    public R<Void> lockUser(@PathVariable Long id) {
        // 检查是否为当前登录用户
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String currentUsername = authentication.getName();
        User currentUser = userService.getUserByUsername(currentUsername);
        
        if (currentUser != null && currentUser.getId().equals(id)) {
            return R.failed("不能锁定当前登录用户");
        }
        
        boolean result = userService.updateStatus(id, 0); // 0表示禁用
        if (result) {
            return R.success(null, "用户锁定成功");
        } else {
            return R.failed("用户锁定失败");
        }
    }
    
    /**
     * 解锁用户（设置状态为启用）
     * @param id 用户ID
     * @return 解锁结果
     */
    @PutMapping("/{id}/unlock")
    public R<Void> unlockUser(@PathVariable Long id) {
        boolean result = userService.updateStatus(id, 1); // 1表示启用
        if (result) {
            return R.success(null, "用户解锁成功");
        } else {
            return R.failed("用户解锁失败");
        }
    }
    
    /**
     * 批量锁定用户
     * @param request 批量锁定请求
     * @return 锁定结果
     */
    @PutMapping("/batch/lock")
    public R<Void> batchLockUsers(@Valid @RequestBody BatchOperationRequest request) {
        // 检查是否包含当前登录用户
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String currentUsername = authentication.getName();
        User currentUser = userService.getUserByUsername(currentUsername);
        
        if (currentUser != null && request.getUserIds().contains(currentUser.getId())) {
            return R.failed("不能锁定当前登录用户");
        }
        
        // 批量锁定
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.in(User::getId, request.getUserIds());
        
        User updateUser = new User();
        updateUser.setStatus(0); // 0表示禁用
        
        boolean result = userService.update(updateUser, queryWrapper);
        if (result) {
            return R.success(null, "批量锁定用户成功");
        } else {
            return R.failed("批量锁定用户失败");
        }
    }
    
    /**
     * 批量解锁用户
     * @param request 批量解锁请求
     * @return 解锁结果
     */
    @PutMapping("/batch/unlock")
    public R<Void> batchUnlockUsers(@Valid @RequestBody BatchOperationRequest request) {
        // 批量解锁
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.in(User::getId, request.getUserIds());
        
        User updateUser = new User();
        updateUser.setStatus(1); // 1表示启用
        
        boolean result = userService.update(updateUser, queryWrapper);
        if (result) {
            return R.success(null, "批量解锁用户成功");
        } else {
            return R.failed("批量解锁用户失败");
        }
    }

    /**
     * 密码重置请求参数
     */
    @Data
    static class ResetPasswordRequest {
        @NotBlank(message = "新密码不能为空")
        @Pattern(regexp = "^.{6,20}$", message = "密码长度必须为6-20位")
        private String newPassword;
    }
    
    /**
     * 批量状态更新请求参数
     */
    @Data
    static class BatchUpdateStatusRequest {
        @NotNull(message = "用户ID列表不能为空")
        private List<Long> userIds;
        
        @NotNull(message = "状态不能为空")
        private Integer status;
    }
    
    /**
     * 批量删除请求参数
     */
    @Data
    static class BatchDeleteRequest {
        @NotNull(message = "用户ID列表不能为空")
        private List<Long> userIds;
    }
    
    /**
     * 批量操作请求参数
     */
    @Data
    static class BatchOperationRequest {
        @NotNull(message = "用户ID列表不能为空")
        private List<Long> userIds;
    }
}