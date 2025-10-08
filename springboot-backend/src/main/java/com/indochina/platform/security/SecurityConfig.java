package com.indochina.platform.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.http.HttpMethod;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import java.util.Arrays;

/**
 * Spring Security配置类
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
public class SecurityConfig {

    @Autowired
    private JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint;

    @Autowired
    private JwtAccessDeniedHandler jwtAccessDeniedHandler;

    @Autowired
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @Autowired
    private UserDetailsService userDetailsService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    /**
     * 配置SecurityFilterChain
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            // 启用CORS并配置
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            // 禁用CSRF
            .csrf(csrf -> csrf.disable())
            // 禁用Session
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            // 异常处理
            .exceptionHandling(exception -> exception
                .authenticationEntryPoint(jwtAuthenticationEntryPoint)
                .accessDeniedHandler(jwtAccessDeniedHandler)
            )
            // 请求授权
            .authorizeHttpRequests(authorize -> authorize
                // 允许所有人访问登录、注册接口，但排除需要认证的接口
                .requestMatchers("/api/auth/login", "/api/auth/register", "/api/auth/logout").permitAll()
                // 允许所有人访问检查接口（用于注册时验证唯一性）
                .requestMatchers("/api/auth/check-email", "/api/auth/check-phone").permitAll()
                // 需要认证的接口
                .requestMatchers("/api/auth/info").authenticated()
                // refresh-token接口允许访问（通过JWT token验证身份）
                .requestMatchers("/api/auth/refresh-token").permitAll()
                // 允许所有人访问管理员登录接口（但不包括需要认证的接口）
                .requestMatchers("/api/admin/auth/login").permitAll()
                .requestMatchers("/api/admin/auth/verify-token").permitAll()
                .requestMatchers("/api/admin/auth/logout").permitAll()
                // refresh-token接口允许访问（通过JWT token验证身份）
                .requestMatchers("/api/admin/auth/refresh-token").permitAll()
                // 获取管理员信息接口需要认证
                .requestMatchers("/api/admin/auth/info").authenticated()
                // 允许所有人访问测试接口
                .requestMatchers("/api/test/**").permitAll()
                // 允许所有人访问验证码接口
                .requestMatchers("/api/captcha/**").permitAll()
                // 权限管理接口通过@PreAuthorize注解控制权限
                // 用户所属企业列表接口需要认证
                .requestMatchers(HttpMethod.GET, "/api/companies/owned-by-user").authenticated()
                // 允许所有人访问企业公开GET接口（返回为脱敏数据）
                .requestMatchers(HttpMethod.GET, "/api/companies/**").permitAll()
                // 企业前台创建接口需要认证（中资企业用户专用）
                .requestMatchers(HttpMethod.POST, "/api/companies/frontend").authenticated()
                // 企业更新接口需要认证（通过@PreAuthorize注解进一步控制权限）
                .requestMatchers(HttpMethod.PUT, "/api/companies/**").authenticated()
                // 允许所有人访问产教联盟公开GET接口
                .requestMatchers(HttpMethod.GET, "/api/alliances/**").permitAll()
                // 允许所有人访问联盟相关公开GET接口
                .requestMatchers(HttpMethod.GET, "/api/alliance/**").permitAll()
                // 统计仪表板接口需要管理员权限
                .requestMatchers(HttpMethod.GET, "/api/statistics/dashboard").authenticated()
                // 其他统计信息接口允许公开访问（小程序首页使用）
                .requestMatchers(HttpMethod.GET, "/api/statistics/**").permitAll()
                // 允许所有人访问联盟项目公开GET接口
                .requestMatchers(HttpMethod.GET, "/api/alliance-projects/**").permitAll()
                // 联盟成员管理接口需要认证（具体路径必须在通用路径之前）
                .requestMatchers(HttpMethod.GET, "/api/alliance-members/page").authenticated()
                .requestMatchers(HttpMethod.GET, "/api/alliance-members/export").authenticated()
                .requestMatchers(HttpMethod.GET, "/api/alliance-members/template").authenticated()
                // 允许所有人访问联盟成员其他公开GET接口
                .requestMatchers(HttpMethod.GET, "/api/alliance-members/**").permitAll()
                // 允许所有人访问新闻公开GET接口（查询、详情）
                .requestMatchers(HttpMethod.GET, "/api/news/**").permitAll()
                // 允许所有人访问新闻分类公开GET接口
                .requestMatchers(HttpMethod.GET, "/api/news-category/**").permitAll()
                // 允许所有人访问学生公开接口
                .requestMatchers(HttpMethod.GET, "/api/public/students/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/students/page").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/students/statistics").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/students/*/detail").permitAll()
                // 允许所有人访问印尼高校公开GET接口
                .requestMatchers(HttpMethod.GET, "/api/schools/indonesia/**").permitAll()
                // 允许所有人访问中国高校公开GET接口，但排除需要认证的接口
                .requestMatchers(HttpMethod.GET, "/api/schools/china/my-school-id").authenticated()
                .requestMatchers(HttpMethod.GET, "/api/schools/china/export").authenticated()
                .requestMatchers(HttpMethod.GET, "/api/schools/china/**").permitAll()
                // 允许所有人访问系统配置公开接口
                .requestMatchers(HttpMethod.GET, "/api/system/config/public").permitAll()
                // 允许所有人访问在线咨询接口
                .requestMatchers("/api/consultation/**").permitAll()
                // 允许所有人访问WebSocket连接（包括升级请求）
                .requestMatchers("/api/ws/**").permitAll()
                // 允许所有人访问Swagger文档
                .requestMatchers("/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**").permitAll()
                // 允许所有人访问静态资源和文件访问接口
                .requestMatchers("/favicon.ico", "/static/**", "/css/**", "/js/**", "/images/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/files/**").permitAll()
                // 允许所有人访问健康检查接口
                .requestMatchers("/actuator/**").permitAll()
                // 其他所有请求需要认证
                .anyRequest().authenticated()
            )
            // 禁用WebSocket的CSRF保护
            .headers(headers -> headers.frameOptions().sameOrigin())
            // 添加JWT过滤器
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    /**
     * 配置DaoAuthenticationProvider
     * 设置hideUserNotFoundExceptions为false，确保UsernameNotFoundException不被包装
     */
    @Bean
    public DaoAuthenticationProvider daoAuthenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder);
        // 关键配置：不隐藏用户未找到异常，确保UsernameNotFoundException能够正确传播
        provider.setHideUserNotFoundExceptions(false);
        return provider;
    }

    /**
     * 认证管理器
     */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
        return authConfig.getAuthenticationManager();
    }

    /**
     * CORS配置源
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        // 明确指定允许的源，而不是使用通配符
        configuration.setAllowedOrigins(Arrays.asList("http://localhost:5173", "http://127.0.0.1:5173"));
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS", "HEAD", "PATCH"));
        // 明确指定允许的头部，包括Authorization
        configuration.setAllowedHeaders(Arrays.asList(
            "Authorization", "Content-Type", "X-Requested-With", "Accept", 
            "Origin", "Access-Control-Request-Method", "Access-Control-Request-Headers"
        ));
        // 设置暴露的头部
        configuration.setExposedHeaders(Arrays.asList("Authorization", "Content-Type"));
        configuration.setAllowCredentials(true);
        configuration.setMaxAge(3600L); // 预检请求缓存时间
        
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}