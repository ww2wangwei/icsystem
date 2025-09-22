package com.indochina.platform.controller;

import com.indochina.platform.common.R;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * 权限测试控制器
 */
@RestController
@RequestMapping("/api/auth-test")
public class AuthTestController {

    /**
     * 获取当前用户认证信息
     */
    @GetMapping("/current-auth")
    public R<Map<String, Object>> getCurrentAuth() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        
        Map<String, Object> authInfo = new HashMap<>();
        if (authentication != null) {
            authInfo.put("name", authentication.getName());
            authInfo.put("authorities", authentication.getAuthorities());
            authInfo.put("principal", authentication.getPrincipal().getClass().getSimpleName());
            authInfo.put("authenticated", authentication.isAuthenticated());
        } else {
            authInfo.put("message", "No authentication found");
        }
        
        return R.success(authInfo);
    }
}