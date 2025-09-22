package com.indochina.platform.controller;

import com.indochina.platform.common.R;
import com.indochina.platform.entity.User;
import com.indochina.platform.enums.UserType;
import com.indochina.platform.security.dto.LoginRequest;
import com.indochina.platform.security.dto.LoginResponse;
import com.indochina.platform.service.UserService;
import com.indochina.platform.util.JwtTokenUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.web.bind.annotation.*;

/**
 * 管理员认证控制器
 * 处理管理员登录和认证请求
 */
@Slf4j
@RestController
@RequestMapping("/api/admin/auth")
@Tag(name = "管理员认证", description = "管理员登录认证相关接口")
public class AdminAuthController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtTokenUtil jwtTokenUtil;

    @Autowired
    private UserService userService;

    @Autowired
    private UserDetailsService userDetailsService;

    /**
     * 管理员登录
     * @param loginRequest 登录请求
     * @return 登录结果
     */
    @PostMapping("/login")
    @Operation(summary = "管理员登录", description = "管理员通过用户名和密码进行登录认证，成功后返回JWT令牌")
    public R<LoginResponse> login(
            @Parameter(description = "登录请求信息，包含用户名、密码和用户类型", required = true)
            @Valid @RequestBody LoginRequest loginRequest) {
        try {
            log.info("管理员登录请求: username={}, userType={}", loginRequest.getUsername(), loginRequest.getUserType());
            
            // 进行身份验证
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            loginRequest.getUsername(),
                            loginRequest.getPassword()
                    )
            );
            
            // 设置认证信息到SecurityContext
            SecurityContextHolder.getContext().setAuthentication(authentication);
            
            // 获取用户信息
            User user = userService.getUserByUsername(loginRequest.getUsername());
            if (user == null) {
                log.warn("用户不存在: {}", loginRequest.getUsername());
                return R.error("用户名、密码或用户类型不正确");
            }
            
            // 验证用户类型匹配
            String requestedUserType = loginRequest.getUserType();
            UserType actualUserType = user.getUserType();
            
            // 检查用户类型是否匹配
            if (!isUserTypeMatched(requestedUserType, actualUserType)) {
                log.warn("用户类型不匹配: username={}, requested={}, actual={}", 
                    loginRequest.getUsername(), requestedUserType, actualUserType);
                return R.error("用户名、密码或用户类型不正确");
            }
            
            // 检查是否为管理员用户
            if (user.getUserType() != UserType.ADMIN && user.getUserType() != UserType.SUPER_ADMIN) {
                log.warn("非管理员用户尝试登录: username={}, userType={}", loginRequest.getUsername(), user.getUserType());
                return R.error("用户名、密码或用户类型不正确");
            }
            
            // 生成JWT令牌
            UserDetails userDetails = (UserDetails) authentication.getPrincipal();
            String token = jwtTokenUtil.generateToken(userDetails);
            
            // 构建登录响应
            LoginResponse loginResponse = new LoginResponse();
            loginResponse.setToken(token);
            loginResponse.setUserId(user.getId());
            loginResponse.setUsername(user.getUsername());
            loginResponse.setNickname(user.getRealName());
            loginResponse.setAvatar(user.getAvatarUrl());
            // 将UserType枚举转换为对应的Integer值（与前端保持一致）
            switch (user.getUserType()) {
                case ADMIN:
                    loginResponse.setUserType(0);
                    break;
                case CHINA_UNIVERSITY:
                    loginResponse.setUserType(1);
                    break;
                case INDONESIA_UNIVERSITY:
                    loginResponse.setUserType(2);
                    break;
                case CHINA_COMPANY:
                    loginResponse.setUserType(3);
                    break;
                case STUDENT:
                    loginResponse.setUserType(4);
                    break;
                case SUPER_ADMIN:
                    loginResponse.setUserType(5);  // SUPER_ADMIN返回5
                    break;
                default:
                    loginResponse.setUserType(4);
            }
            
            // 设置管理员标识
            if (user.getUserType() == UserType.ADMIN || user.getUserType() == UserType.SUPER_ADMIN) {
                loginResponse.setIsAdmin(1);
            } else {
                loginResponse.setIsAdmin(0);
            }
            
            log.info("管理员登录成功: username={}, userType={}", user.getUsername(), user.getUserType());
            return R.success(loginResponse, "登录成功");
            
        } catch (Exception e) {
            log.error("管理员登录失败: username={}, error={}", loginRequest.getUsername(), e.getMessage());
            return R.error("用户名、密码或用户类型不正确");
        }
    }
    
    /**
     * 检查用户类型是否匹配
     * @param requestedUserType 请求的用户类型
     * @param actualUserType 实际的用户类型
     * @return 是否匹配
     */
    private boolean isUserTypeMatched(String requestedUserType, UserType actualUserType) {
        if (requestedUserType == null || actualUserType == null) {
            return false;
        }
        
        // 将前端传入的字符串类型转换为对应的UserType枚举进行比较
        switch (requestedUserType) {
            case "admin":
                return actualUserType == UserType.ADMIN;
            case "super_admin":
                return actualUserType == UserType.SUPER_ADMIN;
            default:
                return false;
        }
    }
    
    /**
     * 获取管理员信息
     * @return 管理员信息
     */
    @GetMapping("/admin-info")
    public R<User> getAdminInfo() {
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
            
            // 检查是否为管理员
            if (user.getUserType() != UserType.ADMIN && user.getUserType() != UserType.SUPER_ADMIN) {
                return R.error("无权限访问");
            }
            
            return R.success(user, "获取成功");
            
        } catch (Exception e) {
            log.error("获取管理员信息失败: {}", e.getMessage());
            return R.error("获取管理员信息失败");
        }
    }
    
    /**
     * 验证管理员Token
     * @return 验证结果
     */
    @GetMapping("/validate-token")
    public R<String> validateToken() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication == null || !authentication.isAuthenticated()) {
                return R.error("Token无效或已过期");
            }
            
            String username = authentication.getName();
            User user = userService.getUserByUsername(username);
            
            if (user == null) {
                return R.error("用户不存在");
            }
            
            // 检查是否为管理员
            if (user.getUserType() != UserType.ADMIN && user.getUserType() != UserType.SUPER_ADMIN) {
                return R.error("无权限访问");
            }
            
            return R.success("Token有效", null);
            
        } catch (Exception e) {
            log.error("验证Token失败: {}", e.getMessage());
            return R.error("Token验证失败");
        }
    }
    
    /**
     * 刷新管理员Token
     * @param request HTTP请求对象
     * @return 刷新结果
     */
    @PostMapping("/refresh-token")
    @Operation(summary = "刷新管理员Token", description = "刷新管理员的JWT令牌，延长登录有效期")
    public R<LoginResponse> refreshToken(HttpServletRequest request) {
        try {
            // 从请求头获取token
            String authHeader = request.getHeader("Authorization");
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return R.error("Token无效或已过期");
            }
            
            String token = authHeader.substring(7);
            
            // 验证token并获取用户信息
            String username;
            try {
                username = jwtTokenUtil.getUsernameFromToken(token);
                if (username == null || jwtTokenUtil.isTokenExpired(token)) {
                    return R.error("Token无效或已过期");
                }
            } catch (Exception e) {
                return R.error("Token无效或已过期");
            }
            
            User user = userService.getUserByUsername(username);
            
            if (user == null) {
                return R.error("用户不存在");
            }
            
            // 检查是否为管理员
            if (user.getUserType() != UserType.ADMIN && user.getUserType() != UserType.SUPER_ADMIN) {
                return R.error("无权限访问");
            }
            
            // 重新生成JWT令牌
            UserDetails userDetails = userDetailsService.loadUserByUsername(username);
            String newToken = jwtTokenUtil.generateToken(userDetails);
            
            // 构建刷新响应
            LoginResponse loginResponse = new LoginResponse();
            loginResponse.setToken(newToken);
            loginResponse.setUserId(user.getId());
            loginResponse.setUsername(user.getUsername());
            loginResponse.setNickname(user.getRealName());
            loginResponse.setAvatar(user.getAvatarUrl());
            
            // 设置用户类型
            switch (user.getUserType()) {
                case ADMIN:
                    loginResponse.setUserType(0);
                    loginResponse.setIsAdmin(1);
                    break;
                case SUPER_ADMIN:
                    loginResponse.setUserType(5);
                    loginResponse.setIsAdmin(1);
                    break;
                default:
                    loginResponse.setUserType(0);
                    loginResponse.setIsAdmin(1);
            }
            
            log.info("管理员Token刷新成功: username={}", user.getUsername());
            return R.success(loginResponse, "Token刷新成功");
            
        } catch (Exception e) {
            log.error("刷新管理员Token失败: {}", e.getMessage());
            return R.error("Token刷新失败");
        }
    }

    /**
     * 管理员退出登录
     * @return 退出结果
     */
    @PostMapping("/logout")
    public R<String> logout() {
        try {
            SecurityContextHolder.clearContext();
            return R.success("退出成功", null);
        } catch (Exception e) {
            log.error("退出登录失败: {}", e.getMessage());
            return R.error("退出登录失败");
        }
    }
}