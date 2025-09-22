package com.indochina.platform.security;

import com.indochina.platform.entity.User;
import com.indochina.platform.enums.UserType;
import com.indochina.platform.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * 自定义UserDetailsService实现
 * 用于Spring Security的用户认证
 */
@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    @Autowired
    private UserService userService;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // 查询用户
        User user = userService.getUserByUsername(username);
        if (user == null) {
            throw new UsernameNotFoundException("用户名不存在");
        }
        
        // 注释：允许所有状态的用户登录，包括未审核用户(status=0)
        // 用户状态检查将在前端进行处理，后端只负责身份验证
        
        // 创建权限列表 - Spring Security需要ROLE_前缀
        String rolePrefix = "ROLE_";
        List<SimpleGrantedAuthority> authorities = new ArrayList<>();
        
        // 根据用户类型添加对应权限
        UserType userType = user.getUserType();
        if (userType != null) {
            switch (userType) {
                case ADMIN:
                    authorities.add(new SimpleGrantedAuthority(rolePrefix + "ADMIN"));
                    break;
                case CHINA_UNIVERSITY:
                    authorities.add(new SimpleGrantedAuthority(rolePrefix + "CHINA_UNIVERSITY"));
                    authorities.add(new SimpleGrantedAuthority(rolePrefix + "UNIVERSITY")); // 保持兼容性
                    break;
                case INDONESIA_UNIVERSITY:
                    authorities.add(new SimpleGrantedAuthority(rolePrefix + "INDONESIA_UNIVERSITY"));
                    authorities.add(new SimpleGrantedAuthority(rolePrefix + "UNIVERSITY")); // 保持兼容性
                    break;
                case CHINA_COMPANY:
                    authorities.add(new SimpleGrantedAuthority(rolePrefix + "CHINA_COMPANY"));
                    authorities.add(new SimpleGrantedAuthority(rolePrefix + "COMPANY")); // 保持兼容性
                    break;
                case STUDENT:
                    authorities.add(new SimpleGrantedAuthority(rolePrefix + "STUDENT"));
                    break;
                case SUPER_ADMIN:
                    authorities.add(new SimpleGrantedAuthority(rolePrefix + "SUPER_ADMIN"));
                    break;
                default:
                    authorities.add(new SimpleGrantedAuthority(rolePrefix + "USER"));
            }
        } else {
            authorities.add(new SimpleGrantedAuthority(rolePrefix + "USER"));
        }
        
        // 默认添加USER角色给所有用户
        authorities.add(new SimpleGrantedAuthority(rolePrefix + "USER"));

        
        // 返回UserPrincipal对象，而不是Spring Security的标准User对象
        return UserPrincipal.create(user, authorities);
    }
}