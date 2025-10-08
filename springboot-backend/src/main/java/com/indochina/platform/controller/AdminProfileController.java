package com.indochina.platform.controller;

import com.indochina.platform.common.R;
import com.indochina.platform.entity.User;
import com.indochina.platform.service.UserService;
import com.indochina.platform.security.UserPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.HashMap;
import java.util.Map;

/**
 * 管理员个人资料控制器
 * 处理管理员个人资料相关请求
 */
@Slf4j
@RestController
@RequestMapping("/api/admin/profile")
@Tag(name = "管理员个人资料", description = "管理员个人资料管理相关接口")
@PreAuthorize("hasAuthority('ROLE_ADMIN') or hasAuthority('ROLE_SUPER_ADMIN')")
public class AdminProfileController {

    @Autowired
    private UserService userService;

    /**
     * 获取管理员个人资料
     * @return 个人资料数据
     */
    @GetMapping("")
    @Operation(summary = "获取管理员个人资料", description = "获取当前登录管理员的个人资料信息")
    public R<Map<String, Object>> getProfile() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication == null || !authentication.isAuthenticated()) {
                return R.error("未登录");
            }

            String username = authentication.getName();
            User user = userService.getUserByUsername(username);

            if (user == null) {
                return R.error("用户不存在");
            }

            // 构建个人资料数据
            Map<String, Object> profileData = new HashMap<>();
            profileData.put("id", user.getId().toString());
            profileData.put("username", user.getUsername());
            profileData.put("realName", user.getRealName());
            profileData.put("email", user.getEmail());
            profileData.put("phone", user.getPhone());
            profileData.put("avatar", user.getAvatarUrl());
            profileData.put("role", user.getUserType().name().toLowerCase());
            profileData.put("status", user.getStatus() == 1 ? "active" : "inactive");
            profileData.put("createdAt", user.getCreateTime());
            profileData.put("lastLoginTime", user.getLastLoginTime());
            profileData.put("loginCount", 0); // 可以从登录日志中统计

            return R.success(profileData, "获取成功");

        } catch (Exception e) {
            log.error("获取管理员个人资料失败: {}", e.getMessage());
            return R.error("获取个人资料失败");
        }
    }

    /**
     * 更新管理员个人资料
     * @param profileData 个人资料更新数据
     * @return 更新结果
     */
    @PutMapping("")
    @Operation(summary = "更新管理员个人资料", description = "更新当前登录管理员的个人资料信息")
    public R<String> updateProfile(@Valid @RequestBody Map<String, Object> profileData) {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication == null || !authentication.isAuthenticated()) {
                return R.error("未登录");
            }

            String username = authentication.getName();
            User user = userService.getUserByUsername(username);

            if (user == null) {
                return R.error("用户不存在");
            }

            // 更新用户信息
            if (profileData.containsKey("realName")) {
                user.setRealName((String) profileData.get("realName"));
            }
            if (profileData.containsKey("email")) {
                user.setEmail((String) profileData.get("email"));
            }
            if (profileData.containsKey("phone")) {
                user.setPhone((String) profileData.get("phone"));
            }

            // 保存更新
            userService.updateById(user);

            return R.success("更新成功");

        } catch (Exception e) {
            log.error("更新管理员个人资料失败: {}", e.getMessage());
            return R.error("更新个人资料失败");
        }
    }

    /**
     * 获取账号设置
     * @return 账号设置数据
     */
    @GetMapping("/account-settings")
    @Operation(summary = "获取账号设置", description = "获取管理员账号设置信息")
    public R<Map<String, Object>> getAccountSettings() {
        try {
            // 构建默认的账号设置数据
            Map<String, Object> settings = new HashMap<>();
            
            // 安全设置
            Map<String, Object> security = new HashMap<>();
            security.put("twoFactorEnabled", false);
            security.put("loginNotification", true);
            security.put("sessionTimeout", 30);
            security.put("passwordExpiry", 90);
            
            // 通知设置
            Map<String, Object> notification = new HashMap<>();
            notification.put("emailNotification", true);
            notification.put("smsNotification", false);
            notification.put("systemAlert", true);
            notification.put("securityAlert", true);
            
            // 偏好设置
            Map<String, Object> preference = new HashMap<>();
            preference.put("language", "zh-CN");
            preference.put("timezone", "Asia/Shanghai");
            preference.put("theme", "light");
            preference.put("pageSize", 20);
            
            // 隐私设置
            Map<String, Object> privacy = new HashMap<>();
            privacy.put("profileVisibility", "private");
            privacy.put("activityLog", true);
            privacy.put("dataSharing", false);
            
            settings.put("security", security);
            settings.put("notification", notification);
            settings.put("preference", preference);
            settings.put("privacy", privacy);

            return R.success(settings, "获取成功");

        } catch (Exception e) {
            log.error("获取账号设置失败: {}", e.getMessage());
            return R.error("获取账号设置失败");
        }
    }

    /**
     * 获取管理员统计信息
     * @return 统计数据
     */
    @GetMapping("/statistics")
    @Operation(summary = "获取管理员统计信息", description = "获取管理员相关的统计数据")
    public R<Map<String, Object>> getStatistics() {
        try {
            Map<String, Object> statistics = new HashMap<>();
            
            // 模拟统计数据
            statistics.put("totalUsers", 150);
            statistics.put("activeUsers", 120);
            statistics.put("totalNews", 45);
            statistics.put("pendingReviews", 8);
            statistics.put("systemAlerts", 3);
            statistics.put("todayLogins", 25);

            return R.success(statistics, "获取成功");

        } catch (Exception e) {
            log.error("获取管理员统计信息失败: {}", e.getMessage());
            return R.error("获取统计信息失败");
        }
    }

    /**
     * 修改密码
     * @param passwordData 密码修改数据
     * @return 修改结果
     */
    @PostMapping("/change-password")
    @Operation(summary = "修改密码", description = "修改管理员登录密码")
    public R<String> changePassword(@Valid @RequestBody Map<String, String> passwordData) {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication == null || !authentication.isAuthenticated()) {
                return R.error("未登录");
            }

            String username = authentication.getName();
            String oldPassword = passwordData.get("currentPassword");
            String newPassword = passwordData.get("newPassword");

            if (oldPassword == null || newPassword == null) {
                return R.error("密码参数不能为空");
            }

            // 调用用户服务修改密码
            boolean success = userService.changePassword(username, oldPassword, newPassword);
            
            if (success) {
                return R.success("密码修改成功");
            } else {
                return R.error("原密码错误");
            }

        } catch (Exception e) {
            log.error("修改密码失败: {}", e.getMessage());
            return R.error("修改密码失败");
        }
    }
}