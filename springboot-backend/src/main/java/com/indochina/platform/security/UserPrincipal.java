package com.indochina.platform.security;

import com.indochina.platform.entity.User;
import com.indochina.platform.enums.UserType;
import lombok.AllArgsConstructor;
import lombok.Data;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.Collections;

/**
 * Spring Security 用户主体类
 */
@Data
@AllArgsConstructor
public class UserPrincipal implements UserDetails {

    private Long id;
    private String username;
    private String password;
    private UserType userType;
    private Integer status;
    private Collection<? extends GrantedAuthority> authorities;

    public static UserPrincipal create(User user) {
        return new UserPrincipal(
                user.getId(),
                user.getUsername(),
                user.getPassword(),
                user.getUserType(),
                user.getStatus(),
                null
        );
    }

    public static UserPrincipal create(User user, Collection<? extends GrantedAuthority> authorities) {
        return new UserPrincipal(
                user.getId(),
                user.getUsername(),
                user.getPassword(),
                user.getUserType(),
                user.getStatus(),
                authorities
        );
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        // 如果有传入的权限列表，优先使用
        if (authorities != null && !authorities.isEmpty()) {
            return authorities;
        }
        
        // 否则使用默认的角色权限逻辑
        if (userType == null) {
            return Collections.singletonList(new SimpleGrantedAuthority("ROLE_USER"));
        }
        
        String rolePrefix = "ROLE_";
        switch (userType) {
            case ADMIN:
                return Collections.singletonList(new SimpleGrantedAuthority(rolePrefix + "ADMIN"));
            case CHINA_UNIVERSITY:
                return Collections.singletonList(new SimpleGrantedAuthority(rolePrefix + "CHINA_UNIVERSITY"));
            case INDONESIA_UNIVERSITY:
                return Collections.singletonList(new SimpleGrantedAuthority(rolePrefix + "INDONESIA_UNIVERSITY"));
            case CHINA_COMPANY:
                return Collections.singletonList(new SimpleGrantedAuthority(rolePrefix + "COMPANY"));
            case STUDENT:
                return Collections.singletonList(new SimpleGrantedAuthority(rolePrefix + "STUDENT"));
            case SUPER_ADMIN:
                return Collections.singletonList(new SimpleGrantedAuthority(rolePrefix + "SUPER_ADMIN"));
            default:
                return Collections.singletonList(new SimpleGrantedAuthority(rolePrefix + "USER"));
        }
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return username;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        // 允许所有用户登录，不检查审核状态
        // 用户状态检查将在前端进行处理
        return true;
    }

    public Long getId() {
        return id;
    }

    public UserType getUserType() {
        return userType;
    }
}