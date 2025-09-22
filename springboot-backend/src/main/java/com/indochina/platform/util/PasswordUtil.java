package com.indochina.platform.util;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * 密码工具类
 */
@Component
public class PasswordUtil {
    
    private static final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
    
    /**
     * 生成BCrypt加密密码
     * @param plainPassword 明文密码
     * @return 加密后的密码
     */
    public static String encode(String plainPassword) {
        return encoder.encode(plainPassword);
    }
    
    /**
     * 验证密码
     * @param plainPassword 明文密码
     * @param hashedPassword 加密密码
     * @return 是否匹配
     */
    public static boolean matches(String plainPassword, String hashedPassword) {
        return encoder.matches(plainPassword, hashedPassword);
    }
    
    /**
     * 主方法，用于生成密码
     */
    public static void main(String[] args) {
        if (args.length == 0) {
            System.out.println("请提供要加密的密码作为参数");
            return;
        }
        
        String plainPassword = args[0];
        String hashedPassword = encode(plainPassword);
        
        System.out.println("原始密码: " + plainPassword);
        System.out.println("加密后密码: " + hashedPassword);
        
        // 验证加密是否正确
        boolean matches = matches(plainPassword, hashedPassword);
        System.out.println("验证结果: " + matches);
    }
}