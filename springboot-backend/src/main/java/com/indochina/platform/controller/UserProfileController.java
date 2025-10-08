package com.indochina.platform.controller;

import com.indochina.platform.common.R;
import com.indochina.platform.entity.User;
import com.indochina.platform.security.SecurityUtils;
import com.indochina.platform.service.UserService;
import com.indochina.platform.service.FileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 前台用户个人资料管理控制器
 * 提供前台用户（中国高校、印尼高校、中资企业、留学生）的个人资料和账号设置功能
 */
@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
@Tag(name = "用户个人资料", description = "前台用户个人资料和账号设置API")
public class UserProfileController {

    private final UserService userService;
    private final FileService fileService;
    private final PasswordEncoder passwordEncoder;
    private final SecurityUtils securityUtils;

    /**
     * 获取当前用户个人资料
     */
    @GetMapping("/profile")
    @Operation(summary = "获取个人资料", description = "获取当前登录用户的个人资料信息")
    public R<UserProfileVO> getUserProfile() {
        User currentUser = securityUtils.getCurrentUser();
        if (currentUser == null) {
            return R.error("用户未登录");
        }

        UserProfileVO profileVO = new UserProfileVO();
        profileVO.setUserId(currentUser.getId());
        profileVO.setUsername(currentUser.getUsername());
        profileVO.setRealName(currentUser.getRealName());
        profileVO.setEmail(currentUser.getEmail());
        profileVO.setPhone(currentUser.getPhone());
        profileVO.setAvatarUrl(currentUser.getAvatarUrl());
        profileVO.setUserType(currentUser.getUserType().getValue());
        profileVO.setUserTypeLabel(currentUser.getUserType().getLabel());
        profileVO.setStatus(currentUser.getStatus());
        profileVO.setCreateTime(currentUser.getCreateTime());
        profileVO.setLastLoginTime(currentUser.getLastLoginTime());
        profileVO.setLastLoginIp(currentUser.getLastLoginIp());

        return R.success(profileVO);
    }

    /**
     * 更新个人资料
     */
    @PutMapping("/profile")
    @Operation(summary = "更新个人资料", description = "更新当前用户的个人资料信息")
    public R<UserProfileVO> updateUserProfile(@Valid @RequestBody UpdateProfileRequest request) {
        User currentUser = securityUtils.getCurrentUser();
        if (currentUser == null) {
            return R.error("用户未登录");
        }

        // 检查邮箱是否被其他用户占用
        if (!currentUser.getEmail().equals(request.getEmail())) {
            User existingUser = userService.getUserByEmail(request.getEmail());
            if (existingUser != null && !existingUser.getId().equals(currentUser.getId())) {
                return R.error("邮箱已被其他用户使用");
            }
        }

        // 检查手机号是否被其他用户占用
        if (!currentUser.getPhone().equals(request.getPhone())) {
            User existingUser = userService.getUserByPhone(request.getPhone());
            if (existingUser != null && !existingUser.getId().equals(currentUser.getId())) {
                return R.error("手机号已被其他用户使用");
            }
        }

        // 更新用户信息
        currentUser.setRealName(request.getRealName());
        currentUser.setEmail(request.getEmail());
        currentUser.setPhone(request.getPhone());
        currentUser.setUpdateTime(LocalDateTime.now());

        boolean success = userService.updateById(currentUser);
        if (success) {
            // 返回更新后的用户资料信息
            UserProfileVO profileVO = new UserProfileVO();
            profileVO.setUserId(currentUser.getId());
            profileVO.setUsername(currentUser.getUsername());
            profileVO.setRealName(currentUser.getRealName());
            profileVO.setEmail(currentUser.getEmail());
            profileVO.setPhone(currentUser.getPhone());
            profileVO.setAvatarUrl(currentUser.getAvatarUrl());
            profileVO.setUserType(currentUser.getUserType().getValue());
            profileVO.setUserTypeLabel(currentUser.getUserType().getLabel());
            profileVO.setStatus(currentUser.getStatus());
            profileVO.setCreateTime(currentUser.getCreateTime());
            profileVO.setLastLoginTime(currentUser.getLastLoginTime());
            profileVO.setLastLoginIp(currentUser.getLastLoginIp());
            
            return R.success(profileVO);
        } else {
            return R.error("个人资料更新失败");
        }
    }

    /**
     * 上传头像
     */
    @PostMapping("/avatar")
    @Operation(summary = "上传头像", description = "上传用户头像图片")
    public R<String> uploadAvatar(@RequestParam("file") MultipartFile file) {
        User currentUser = securityUtils.getCurrentUser();
        if (currentUser == null) {
            return R.error("用户未登录");
        }

        try {
            String avatarUrl = fileService.uploadFile(file, "avatar");
            currentUser.setAvatarUrl(avatarUrl);
            currentUser.setUpdateTime(LocalDateTime.now());
            
            boolean success = userService.updateById(currentUser);
            if (success) {
                return R.success(avatarUrl);
            } else {
                return R.error("头像更新失败");
            }
        } catch (Exception e) {
            return R.error("头像上传失败：" + e.getMessage());
        }
    }

    /**
     * 删除头像
     */
    @DeleteMapping("/avatar")
    @Operation(summary = "删除头像", description = "删除用户头像，恢复为默认头像")
    public R<String> deleteAvatar() {
        User currentUser = securityUtils.getCurrentUser();
        if (currentUser == null) {
            return R.error("用户未登录");
        }

        try {
            // 清空头像URL
            currentUser.setAvatarUrl(null);
            currentUser.setUpdateTime(LocalDateTime.now());
            
            boolean success = userService.updateById(currentUser);
            if (success) {
                return R.success("头像删除成功");
            } else {
                return R.error("头像删除失败");
            }
        } catch (Exception e) {
            return R.error("头像删除失败：" + e.getMessage());
        }
    }

    /**
     * 修改密码
     */
    @PutMapping("/password")
    @Operation(summary = "修改密码", description = "修改当前用户的登录密码")
    public R<String> changePassword(@Valid @RequestBody ChangePasswordRequest request) {
        User currentUser = securityUtils.getCurrentUser();
        if (currentUser == null) {
            return R.error("用户未登录");
        }

        // 验证原密码
        System.out.println("DEBUG: 输入的原密码: " + request.getOldPassword());
        System.out.println("DEBUG: 数据库中的密码: " + currentUser.getPassword());
        System.out.println("DEBUG: 密码匹配结果: " + passwordEncoder.matches(request.getOldPassword(), currentUser.getPassword()));
        
        if (!passwordEncoder.matches(request.getOldPassword(), currentUser.getPassword())) {
            return R.error("原密码错误");
        }

        // 更新密码
        String encodedPassword = passwordEncoder.encode(request.getNewPassword());
        currentUser.setPassword(encodedPassword);
        currentUser.setUpdateTime(LocalDateTime.now());

        boolean success = userService.updateById(currentUser);
        if (success) {
            return R.success("密码修改成功");
        } else {
            return R.error("密码修改失败");
        }
    }

    /**
     * 获取安全信息
     */
    @GetMapping("/security-info")
    @Operation(summary = "获取安全信息", description = "获取用户安全相关信息")
    public R<SecurityInfoVO> getSecurityInfo() {
        User currentUser = securityUtils.getCurrentUser();
        if (currentUser == null) {
            return R.error("用户未登录");
        }

        SecurityInfoVO securityInfo = new SecurityInfoVO();
        securityInfo.setLastLoginTime(currentUser.getLastLoginTime());
        securityInfo.setLastLoginIp(currentUser.getLastLoginIp());
        securityInfo.setAccountStatus(currentUser.getStatus() == 1 ? "正常" : "已禁用");
        securityInfo.setCreateTime(currentUser.getCreateTime());

        return R.success(securityInfo);
    }

    // DTO类定义

    /**
     * 用户个人资料VO
     */
    @Data
    public static class UserProfileVO {
        private Long userId;
        private String username;
        private String realName;
        private String email;
        private String phone;
        private String avatarUrl;
        private String userType;
        private String userTypeLabel;
        private Integer status;
        private LocalDateTime createTime;
        private LocalDateTime lastLoginTime;
        private String lastLoginIp;
    }

    /**
     * 更新个人资料请求
     */
    @Data
    public static class UpdateProfileRequest {
        @NotBlank(message = "真实姓名不能为空")
        @Size(max = 50, message = "真实姓名长度不能超过50个字符")
        private String realName;

        @NotBlank(message = "邮箱不能为空")
        @Email(message = "邮箱格式不正确")
        private String email;

        @NotBlank(message = "手机号不能为空")
        @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
        private String phone;
    }

    /**
     * 修改密码请求
     */
    @Data
    public static class ChangePasswordRequest {
        @NotBlank(message = "原密码不能为空")
        private String oldPassword;

        @NotBlank(message = "新密码不能为空")
        @Size(min = 8, max = 20, message = "新密码长度必须为8-20位")
        @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)[a-zA-Z\\d!@#$%^&*]{8,}$", 
                message = "密码必须包含大小写字母和数字，可包含特殊字符!@#$%^&*")
        private String newPassword;

        @NotBlank(message = "确认密码不能为空")
        private String confirmPassword;
    }

    /**
     * 安全信息VO
     */
    @Data
    public static class SecurityInfoVO {
        private LocalDateTime lastLoginTime;
        private String lastLoginIp;
        private String accountStatus;
        private LocalDateTime createTime;
    }
}