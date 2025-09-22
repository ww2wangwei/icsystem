package com.indochina.platform.controller;

import com.indochina.platform.common.R;
import com.indochina.platform.entity.User;
import com.indochina.platform.enums.UserType;
import com.indochina.platform.security.dto.LoginRequest;
import com.indochina.platform.security.dto.LoginResponse;
import com.indochina.platform.security.dto.RegisterRequest;
import com.indochina.platform.service.UserService;
import com.indochina.platform.service.PasswordResetService;
import com.indochina.platform.service.GraphicCaptchaService;
import com.indochina.platform.util.JwtTokenUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Email;
import lombok.Data;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
import java.util.HashMap;

/**
 * 认证控制器
 * 处理用户登录和注册请求
 */
@RestController
@RequestMapping("/api/auth")
@Tag(name = "用户认证", description = "用户登录、注册、密码重置等认证相关接口")
public class AuthController {

    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtTokenUtil jwtTokenUtil;

    @Autowired
    private UserService userService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private PasswordResetService passwordResetService;
    
    @Autowired
    private GraphicCaptchaService graphicCaptchaService;

    /**
     * 测试接口
     */
    @GetMapping("/test")
    @Operation(summary = "测试接口", description = "用于测试认证模块是否正常工作")
    public R<String> test() {
        return R.success("测试成功", "接口正常工作");
    }
    

    /**
     * 用户登录
     * @param loginRequest 登录请求
     * @return 登录结果
     */
    @PostMapping("/login")
    @Operation(summary = "用户登录", description = "用户通过用户名、密码和用户类型进行登录认证，成功后返回JWT令牌")
    public R<LoginResponse> login(
            @Parameter(description = "登录请求信息，包含用户名、密码和用户类型", required = true)
            @Valid @RequestBody LoginRequest loginRequest) {
        try {
            // 验证图形验证码（如果提供了验证码信息）
            if (loginRequest.getCaptchaToken() != null && loginRequest.getCaptchaCode() != null) {
                if (!graphicCaptchaService.isVerifyTokenValid(loginRequest.getCaptchaToken()) &&
                    !graphicCaptchaService.consumeVerifyToken(loginRequest.getCaptchaToken())) {
                    return R.error("验证码已过期或无效，请重新获取");
                }
            }
            
            // 首先验证用户是否存在以及用户类型是否匹配
            User user = userService.getUserByUsername(loginRequest.getUsername());
            if (user == null) {
                return R.error("用户名、密码或用户类型不正确");
            }
            
            // 验证用户类型是否匹配
            UserType requestUserType = convertStringToUserType(loginRequest.getUserType());
            if (requestUserType == null || !requestUserType.equals(user.getUserType())) {
                return R.error("用户名、密码或用户类型不正确");
            }
            
            // 进行身份验证（用户名和密码）
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            loginRequest.getUsername(),
                            loginRequest.getPassword()
                    )
            );
            
            // 设置认证信息到SecurityContext
            SecurityContextHolder.getContext().setAuthentication(authentication);
            
            // 生成JWT令牌
            UserDetails userDetails = (UserDetails) authentication.getPrincipal();
            String token = jwtTokenUtil.generateToken(userDetails);
            
            // 构建登录响应
            LoginResponse loginResponse = new LoginResponse();
            loginResponse.setToken(token);
            loginResponse.setUserId(user.getId());
            loginResponse.setUsername(user.getUsername());
            loginResponse.setNickname(user.getRealName()); // 使用realName
            loginResponse.setAvatar(user.getAvatarUrl()); // 使用avatarUrl
            loginResponse.setStatus(user.getStatus()); // 添加用户状态
            // 将UserType枚举转换为对应的Integer值（临时兼容）
            if (user.getUserType() != null) {
                switch (user.getUserType()) {
                    case ADMIN:
                        loginResponse.setUserType(0);
                        loginResponse.setIsAdmin(1);
                        break;
                    case CHINA_UNIVERSITY:
                        loginResponse.setUserType(1);
                        loginResponse.setIsAdmin(0);
                        break;
                    case INDONESIA_UNIVERSITY:
                        loginResponse.setUserType(2);
                        loginResponse.setIsAdmin(0);
                        break;
                    case CHINA_COMPANY:
                        loginResponse.setUserType(3);
                        loginResponse.setIsAdmin(0);
                        break;
                    case STUDENT:
                        loginResponse.setUserType(4);
                        loginResponse.setIsAdmin(0);
                        break;
                    case SUPER_ADMIN:
                        loginResponse.setUserType(5);  // 修复：SUPER_ADMIN应该返回5
                        loginResponse.setIsAdmin(1);
                        break;
                    default:
                        loginResponse.setUserType(4);
                        loginResponse.setIsAdmin(0);
                }
            } else {
                loginResponse.setUserType(4);
                loginResponse.setIsAdmin(0);
            }
            
            return R.success(loginResponse, "登录成功");
        } catch (org.springframework.security.authentication.BadCredentialsException e) {
            // 记录详细的异常信息用于调试
            logger.error("BadCredentialsException详情: message={}, cause={}", e.getMessage(), e.getCause());
            
            // 检查异常消息是否包含审核相关信息
            if (e.getMessage() != null && e.getMessage().contains("审核")) {
                return R.failed(e.getMessage());
            }
            
            // 检查是否是用户状态相关的异常
            Throwable cause = e.getCause();
            while (cause != null) {
                if (cause instanceof org.springframework.security.core.userdetails.UsernameNotFoundException) {
                    org.springframework.security.core.userdetails.UsernameNotFoundException unfe = 
                        (org.springframework.security.core.userdetails.UsernameNotFoundException) cause;
                    // 如果是账户审核相关的消息，直接返回
                    if (unfe.getMessage().contains("审核")) {
                        return R.failed(unfe.getMessage());
                    }
                    break;
                }
                cause = cause.getCause();
            }
            
            // 用户名、密码或用户类型不正确
            return R.failed("用户名、密码或用户类型不正确");
        } catch (Exception e) {
            // 其他异常，记录日志并返回通用错误信息
            logger.error("登录过程中发生异常: ", e);
            return R.failed("用户名、密码或用户类型不正确");
        }
    }

    /**
     * 用户注册
     * @param registerRequest 注册请求
     * @return 注册结果
     */
    @PostMapping("/register")
    @Operation(summary = "用户注册", description = "新用户注册，需要提供用户名、密码、邮箱等基本信息")
    public R<Void> register(
            @Parameter(description = "注册请求信息，包含用户名、密码、邮箱等", required = true)
            @Valid @RequestBody RegisterRequest registerRequest) {
        // 检查两次密码是否一致
        if (!registerRequest.getPassword().equals(registerRequest.getConfirmPassword())) {
            return R.failed("两次输入的密码不一致");
        }
        
        // 检查用户名是否已存在
        if (userService.getUserByUsername(registerRequest.getUsername()) != null) {
            return R.failed("用户名已存在");
        }
        
        // 检查邮箱是否已存在
        if (registerRequest.getEmail() != null && !registerRequest.getEmail().trim().isEmpty()) {
            if (userService.getUserByEmail(registerRequest.getEmail()) != null) {
                return R.failed("邮箱已被注册");
            }
        }
        
        // 检查手机号是否已存在
        if (registerRequest.getPhone() != null && !registerRequest.getPhone().trim().isEmpty()) {
            if (userService.getUserByPhone(registerRequest.getPhone()) != null) {
                return R.failed("手机号已被注册");
            }
        }
        
        // 创建用户对象
        User user = new User();
        user.setUsername(registerRequest.getUsername());
        user.setPassword(registerRequest.getPassword());
        user.setRealName(registerRequest.getNickname()); // 使用realName
        user.setEmail(registerRequest.getEmail());
        user.setPhone(registerRequest.getPhone());
        // 将Integer类型的userType转换为UserType枚举
        UserType userType = convertIntegerToUserType(registerRequest.getUserType());
        user.setUserType(userType);
        user.setStatus(0); // 默认禁用状态，需要管理员审核后启用
        
        // 注册用户
        boolean result = userService.register(user);
        if (result) {
            return R.success(null, "注册成功");
        } else {
            return R.failed("注册失败，请检查输入信息");
        }
    }

    /**
     * 重置密码
     * @param request 重置密码请求
     * @return 重置结果
     */
    @PostMapping("/reset-password")
    @Operation(summary = "重置密码", description = "通过用户名和邮箱验证后重置用户密码")
    public R<Void> resetPassword(
            @Parameter(description = "重置密码请求信息，包含用户名、邮箱和新密码", required = true)
            @Valid @RequestBody ResetPasswordRequest request) {
        // 验证用户名和邮箱
        User user = userService.getUserByUsername(request.getUsername());
        if (user == null) {
            return R.failed("用户不存在");
        }
        
        if (!request.getEmail().equals(user.getEmail())) {
            return R.failed("邮箱不匹配");
        }
        
        // 检查两次密码是否一致
        if (!request.getNewPassword().equals(request.getConfirmPassword())) {
            return R.failed("两次输入的密码不一致");
        }
        
        // 重置密码
        boolean result = userService.resetPassword(user.getId(), request.getNewPassword());
        if (result) {
            return R.success(null, "密码重置成功");
        } else {
            return R.failed("密码重置失败");
        }
    }

    /**
     * 修改密码
     * @param request 修改密码请求
     * @return 修改结果
     */
    @PutMapping("/password")
    @PreAuthorize("isAuthenticated()")
    public R<Void> changePassword(@Valid @RequestBody ChangePasswordRequest request) {
        // 获取当前用户
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        User user = userService.getUserByUsername(username);
        
        if (user == null) {
            return R.failed("用户不存在");
        }
        
        // 验证旧密码
        if (!passwordEncoder.matches(request.getOldPassword(), user.getPassword())) {
            return R.failed("原密码错误");
        }
        
        // 检查两次新密码是否一致
        if (!request.getNewPassword().equals(request.getConfirmPassword())) {
            return R.failed("两次输入的密码不一致");
        }
        
        // 修改密码
        boolean result = userService.resetPassword(user.getId(), request.getNewPassword());
        if (result) {
            return R.success(null, "密码修改成功");
        } else {
            return R.failed("密码修改失败");
        }
    }

    /**
     * 获取当前用户信息
     * @return 用户信息
     */
    @GetMapping("/info")
    @PreAuthorize("isAuthenticated()")
    public R<User> getCurrentUserInfo() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        User user = userService.getUserByUsername(username);
        
        if (user != null) {
            // 清除敏感信息
            user.setPassword(null);
            return R.success(user);
        } else {
            return R.failed("用户不存在");
        }
    }

    /**
     * 更新当前用户信息
     * @param request 用户信息更新请求
     * @return 更新结果
     */
    @PutMapping("/info")
    @PreAuthorize("isAuthenticated()")
    public R<User> updateCurrentUserInfo(@Valid @RequestBody UpdateUserInfoRequest request) {
        try {
            logger.info("开始更新用户信息，请求数据: {}", request);
            
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String username = authentication.getName();
            logger.info("当前用户: {}", username);
            
            User currentUser = userService.getUserByUsername(username);
            
            if (currentUser == null) {
                logger.warn("用户不存在: {}", username);
                return R.failed("用户不存在");
            }
            
            logger.info("找到用户: {}, ID: {}", currentUser.getUsername(), currentUser.getId());
            
            // 更新用户信息（只允许更新部分字段）
            if (request.getRealName() != null && !request.getRealName().trim().isEmpty()) {
                logger.info("更新真实姓名: {} -> {}", currentUser.getRealName(), request.getRealName().trim());
                currentUser.setRealName(request.getRealName().trim());
            }
            if (request.getEmail() != null && !request.getEmail().trim().isEmpty()) {
                // 检查邮箱是否已被其他用户使用
                User existingUser = userService.getUserByEmail(request.getEmail());
                if (existingUser != null && !existingUser.getId().equals(currentUser.getId())) {
                    logger.warn("邮箱已被其他用户使用: {}", request.getEmail());
                    return R.failed("该邮箱已被其他用户使用");
                }
                logger.info("更新邮箱: {} -> {}", currentUser.getEmail(), request.getEmail().trim());
                currentUser.setEmail(request.getEmail().trim());
            }
            if (request.getPhone() != null && !request.getPhone().trim().isEmpty()) {
                // 检查手机号是否已被其他用户使用
                User existingUser = userService.getUserByPhone(request.getPhone());
                if (existingUser != null && !existingUser.getId().equals(currentUser.getId())) {
                    logger.warn("手机号已被其他用户使用: {}", request.getPhone());
                    return R.failed("该手机号已被其他用户使用");
                }
                logger.info("更新手机号: {} -> {}", currentUser.getPhone(), request.getPhone().trim());
                currentUser.setPhone(request.getPhone().trim());
            }
            if (request.getAvatarUrl() != null) {
                logger.info("更新头像URL: {} -> {}", currentUser.getAvatarUrl(), request.getAvatarUrl());
                currentUser.setAvatarUrl(request.getAvatarUrl());
            }
            
            // 保存更新
            logger.info("开始保存用户信息更新");
            boolean result = userService.updateById(currentUser);
            logger.info("保存结果: {}", result);
            
            if (result) {
                // 清除敏感信息后返回
                currentUser.setPassword(null);
                logger.info("用户信息更新成功");
                return R.success(currentUser, "用户信息更新成功");
            } else {
                logger.error("用户信息更新失败，数据库更新返回false");
                return R.failed("用户信息更新失败");
            }
        } catch (Exception e) {
            logger.error("更新用户信息失败，异常信息: ", e);
            return R.failed("用户信息更新失败：" + e.getMessage());
        }
    }

    /**
     * 验证token有效性
     * @return 验证结果
     */
    @GetMapping("/validate-token")
    @PreAuthorize("isAuthenticated()")
    public R<String> validateToken() {
        try {
            // 如果能到达这里，说明JWT过滤器已经验证了token的有效性
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication != null && authentication.isAuthenticated()) {
                logger.info("Token验证成功，用户: {}", authentication.getName());
                return R.success("Token有效");
            } else {
                logger.warn("Token验证失败：未找到有效的认证信息");
                return R.error("Token无效");
            }
        } catch (Exception e) {
            logger.error("Token验证过程中发生错误", e);
            return R.error("Token验证失败");
        }
    }

    /**
     * 刷新token
     * @return 新的token信息
     */
    @PostMapping("/refresh-token")
    @PreAuthorize("isAuthenticated()")
    public R<LoginResponse> refreshToken() {
        try {
            // 获取当前用户
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String username = authentication.getName();
            User user = userService.getUserByUsername(username);
            
            if (user == null) {
                return R.failed("用户不存在");
            }
            
            // 重新生成JWT令牌
            UserDetails userDetails = (UserDetails) authentication.getPrincipal();
            String newToken = jwtTokenUtil.generateToken(userDetails);
            
            // 构建刷新响应
            LoginResponse loginResponse = new LoginResponse();
            loginResponse.setToken(newToken);
            loginResponse.setUserId(user.getId());
            loginResponse.setUsername(user.getUsername());
            loginResponse.setNickname(user.getRealName());
            loginResponse.setAvatar(user.getAvatarUrl());
            loginResponse.setStatus(user.getStatus()); // 添加用户状态
            
            // 设置用户类型
            if (user.getUserType() != null) {
                switch (user.getUserType()) {
                    case ADMIN:
                        loginResponse.setUserType(0);
                        loginResponse.setIsAdmin(1);
                        break;
                    case CHINA_UNIVERSITY:
                        loginResponse.setUserType(1);
                        loginResponse.setIsAdmin(0);
                        break;
                    case INDONESIA_UNIVERSITY:
                        loginResponse.setUserType(2);
                        loginResponse.setIsAdmin(0);
                        break;
                    case CHINA_COMPANY:
                        loginResponse.setUserType(3);
                        loginResponse.setIsAdmin(0);
                        break;
                    case STUDENT:
                        loginResponse.setUserType(4);
                        loginResponse.setIsAdmin(0);
                        break;
                    case SUPER_ADMIN:
                        loginResponse.setUserType(5);  // 修复：SUPER_ADMIN应该返回5
                        loginResponse.setIsAdmin(1);
                        break;
                    default:
                        loginResponse.setUserType(4);
                        loginResponse.setIsAdmin(0);
                }
            } else {
                loginResponse.setUserType(4);
                loginResponse.setIsAdmin(0);
            }
            
            return R.success(loginResponse, "Token刷新成功");
        } catch (Exception e) {
            return R.failed("Token刷新失败");
        }
    }

    /**
     * 退出登录
     * @return 退出结果
     */
    @PostMapping("/logout")
    @PreAuthorize("isAuthenticated()")
    public R<Void> logout() {
        // 清除SecurityContext
        SecurityContextHolder.clearContext();
        return R.success(null, "退出成功");
    }

    /**
     * 检查邮箱是否已存在
     * @param email 邮箱地址
     * @return 检查结果
     */
    @GetMapping("/check-email")
    @Operation(summary = "检查邮箱是否已存在", description = "用于注册时验证邮箱唯一性")
    public R<Map<String, Boolean>> checkEmailExists(
            @Parameter(description = "邮箱地址", required = true)
            @RequestParam String email) {
        boolean exists = userService.getUserByEmail(email) != null;
        Map<String, Boolean> result = Map.of("exists", exists);
        return R.success(result);
    }

    /**
     * 检查手机号是否已存在
     * @param phone 手机号
     * @return 检查结果
     */
    @GetMapping("/check-phone")
    @Operation(summary = "检查手机号是否已存在", description = "用于注册时验证手机号唯一性")
    public R<Map<String, Boolean>> checkPhoneExists(
            @Parameter(description = "手机号", required = true)
            @RequestParam String phone) {
        boolean exists = userService.getUserByPhone(phone) != null;
        Map<String, Boolean> result = Map.of("exists", exists);
        return R.success(result);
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
     * 将字符串类型的用户类型转换为UserType枚举
     */
    private UserType convertStringToUserType(String userType) {
        if (userType == null || userType.trim().isEmpty()) {
            return null;
        }
        
        try {
            // 首先尝试直接匹配枚举名称
            return UserType.valueOf(userType.toUpperCase());
        } catch (IllegalArgumentException e) {
            // 如果直接匹配失败，尝试根据中文描述匹配
            switch (userType.trim()) {
                case "中国高校":
                    return UserType.CHINA_UNIVERSITY;
                case "印尼高校":
                    return UserType.INDONESIA_UNIVERSITY;
                case "中资企业":
                    return UserType.CHINA_COMPANY;
                case "留学生":
                    return UserType.STUDENT;
                case "管理员":
                    return UserType.ADMIN;
                case "超级管理员":
                    return UserType.SUPER_ADMIN;
                default:
                    return null;
            }
        }
    }

    /**
     * 重置密码请求参数
     */
    @Data
    static class ResetPasswordRequest {
        @NotBlank(message = "用户名不能为空")
        private String username;
        
        @NotBlank(message = "邮箱不能为空")
        private String email;
        
        @NotBlank(message = "新密码不能为空")
        @Pattern(regexp = "^.{6,20}$", message = "密码长度必须为6-20位")
        private String newPassword;
        
        @NotBlank(message = "确认密码不能为空")
        private String confirmPassword;
    }
    
    /**
     * 修改密码请求参数
     */
    @Data
    static class ChangePasswordRequest {
        @NotBlank(message = "原密码不能为空")
        private String oldPassword;
        
        @NotBlank(message = "新密码不能为空")
        @Pattern(regexp = "^.{6,20}$", message = "密码长度必须为6-20位")
        private String newPassword;
        
        @NotBlank(message = "确认密码不能为空")
        private String confirmPassword;
    }

    /**
     * 发起密码重置请求
     * @param request 密码重置请求
     * @return 重置结果
     */
    @PostMapping("/forgot-password")
    public R<Void> forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
        boolean result = passwordResetService.requestPasswordReset(request.getUsernameOrEmail());
        if (result) {
            return R.success(null, "密码重置邮件已发送，请检查您的邮箱");
        } else {
            return R.failed("用户不存在或邮箱未配置");
        }
    }

    /**
     * 验证重置令牌
     * @param request 验证请求
     * @return 验证结果
     */
    @PostMapping("/validate-reset-token")
    public R<Void> validateResetToken(@Valid @RequestBody ValidateTokenRequest request) {
        boolean isValid = passwordResetService.validateResetToken(request.getToken());
        if (isValid) {
            return R.success(null, "令牌有效");
        } else {
            return R.failed("令牌无效或已过期");
        }
    }

    /**
     * 通过令牌重置密码
     * @param request 重置请求
     * @return 重置结果
     */
    @PostMapping("/reset-password-by-token")
    public R<Void> resetPasswordByToken(@Valid @RequestBody ResetPasswordByTokenRequest request) {
        // 检查两次密码是否一致
        if (!request.getNewPassword().equals(request.getConfirmPassword())) {
            return R.failed("两次输入的密码不一致");
        }
        
        boolean result = passwordResetService.resetPasswordByToken(request.getToken(), request.getNewPassword());
        if (result) {
            return R.success(null, "密码重置成功");
        } else {
            return R.failed("密码重置失败，请检查令牌是否有效");
        }
    }

    /**
     * 忘记密码请求参数
     */
    @Data
    static class ForgotPasswordRequest {
        @NotBlank(message = "用户名或邮箱不能为空")
        private String usernameOrEmail;
    }

    /**
     * 验证令牌请求参数
     */
    @Data
    static class ValidateTokenRequest {
        @NotBlank(message = "令牌不能为空")
        private String token;
    }

    /**
     * 通过令牌重置密码请求参数
     */
    @Data
    static class ResetPasswordByTokenRequest {
        @NotBlank(message = "令牌不能为空")
        private String token;
        
        @NotBlank(message = "新密码不能为空")
        @Pattern(regexp = "^.{6,20}$", message = "密码长度必须为6-20位")
        private String newPassword;
        
        @NotBlank(message = "确认密码不能为空")
        private String confirmPassword;
    }

    /**
     * 更新用户信息请求参数
     */
    @Data
    static class UpdateUserInfoRequest {
        @Size(max = 50, message = "真实姓名长度不能超过50个字符")
        private String realName;
        
        @Email(message = "邮箱格式不正确")
        @Size(max = 100, message = "邮箱长度不能超过100个字符")
        private String email;
        
        @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
        private String phone;
        
        @Size(max = 500, message = "头像URL长度不能超过500个字符")
        private String avatarUrl;
    }
}