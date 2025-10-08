package com.indochina.platform.security;

import com.indochina.platform.util.JwtTokenUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;

import java.util.Arrays;
import java.util.Collection;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

/**
 * JWT认证过滤器
 * 用于从请求中提取JWT令牌并进行认证
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    
    private static final Logger logger = LoggerFactory.getLogger(JwtAuthenticationFilter.class);

    @Autowired
    private JwtTokenUtil jwtTokenUtil;

    @Autowired
    private UserDetailsService userDetailsService;

    @Value("${jwt.header}")
    private String tokenHeader;

    @Value("${jwt.token-prefix}")
    private String tokenPrefix;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        
        // 跳过不需要认证的路径
        String requestPath = request.getRequestURI();
        String method = request.getMethod();
        if (requestPath != null && (requestPath.equals("/api/auth/login") || 
                                   requestPath.equals("/api/auth/register") ||
                                   requestPath.equals("/api/auth/test-password") ||
                                   requestPath.equals("/api/auth/generate-password") ||
                                   requestPath.equals("/api/admin/auth/login") ||
                                   requestPath.startsWith("/api/consultation/") ||
                                   // 跳过中国高校公开GET接口（与SecurityConfig保持一致），但排除需要认证的接口
                                   ("GET".equals(method) && requestPath.startsWith("/api/schools/china/") && 
                                    !requestPath.equals("/api/schools/china/my-school-id") && 
                                    !requestPath.equals("/api/schools/china/export") &&
                                    !requestPath.equals("/api/schools/china/template")) ||
                                   // 跳过印尼高校公开GET接口，但排除需要认证的接口
                                   ("GET".equals(method) && requestPath.startsWith("/api/schools/indonesia/") && 
                                    !requestPath.equals("/api/schools/indonesia/export") &&
                                    !requestPath.equals("/api/schools/indonesia/import/template")) ||
                                   // 跳过企业公开GET接口，但排除需要认证的接口
                                   ("GET".equals(method) && requestPath.startsWith("/api/companies/") && 
                                    !requestPath.equals("/api/companies/export") &&
                                    !requestPath.equals("/api/companies/import/template") &&
                                    !requestPath.equals("/api/companies/template") &&
                                    !requestPath.equals("/api/companies/owned-by-user")) ||
                                   // 跳过产教联盟公开GET接口
                                   ("GET".equals(method) && requestPath.startsWith("/api/alliances/")) ||
                                   ("GET".equals(method) && requestPath.startsWith("/api/alliance/")) ||
                                   // 跳过统计信息公开GET接口，但排除需要认证的dashboard接口
                                   ("GET".equals(method) && requestPath.startsWith("/api/statistics/") && !requestPath.equals("/api/statistics/dashboard")) ||
                                   // 跳过联盟项目公开GET接口
                                   ("GET".equals(method) && requestPath.startsWith("/api/alliance-projects/")) ||
                                   // 跳过联盟成员公开GET接口，但排除需要认证的page、export和template接口
                                   ("GET".equals(method) && requestPath.startsWith("/api/alliance-members/") && 
                                    !requestPath.equals("/api/alliance-members/page") && 
                                    !requestPath.equals("/api/alliance-members/export") &&
                                    !requestPath.equals("/api/alliance-members/template")) ||
                                   // 跳过新闻公开GET接口
                                   ("GET".equals(method) && requestPath.startsWith("/api/news/")) ||
                                   // 跳过新闻分类公开GET接口
                                   ("GET".equals(method) && requestPath.startsWith("/api/news-category/")) ||
                                   // 跳过学生公开GET接口
                                   ("GET".equals(method) && requestPath.startsWith("/api/public/students/")) ||
                                   ("GET".equals(method) && requestPath.equals("/api/students/page")) ||
                                   ("GET".equals(method) && requestPath.equals("/api/students/statistics")) ||
                                   ("GET".equals(method) && requestPath.matches("/api/students/.*/detail")) ||
                                   // 跳过系统配置公开接口
                                   ("GET".equals(method) && requestPath.equals("/api/system/config/public")) ||
                                   requestPath.startsWith("/swagger-ui/") ||
                                   requestPath.equals("/swagger-ui.html") ||
                                   requestPath.startsWith("/v3/api-docs") ||
                                   requestPath.equals("/favicon.ico") ||
                                   requestPath.startsWith("/static/") ||
                                   requestPath.startsWith("/css/") ||
                                   requestPath.startsWith("/js/") ||
                                   requestPath.startsWith("/images/"))) {
            logger.info("跳过JWT认证：" + method + " " + requestPath);
            chain.doFilter(request, response);
            return;
        }
        
        // 获取请求头中的JWT令牌
        String jwtToken = getJwtFromRequest(request);
        
        // 如果令牌存在且SecurityContext中没有认证信息
        if (StringUtils.hasText(jwtToken) && SecurityContextHolder.getContext().getAuthentication() == null) {
            try {
                logger.info("处理JWT令牌: " + jwtToken.substring(0, Math.min(50, jwtToken.length())) + "...");
                // 从令牌中获取用户名
                String username = jwtTokenUtil.getUsernameFromToken(jwtToken);
                logger.info("从令牌中获取用户名: " + username);
                
                if (StringUtils.hasText(username)) {
                    // 加载用户详情
                    UserDetails userDetails = userDetailsService.loadUserByUsername(username);
                    logger.info("加载用户详情成功: " + userDetails.getUsername() + ", 权限: " + userDetails.getAuthorities());
                    
                    // 验证令牌
                    if (jwtTokenUtil.validateToken(jwtToken, userDetails)) {
                        logger.info("JWT令牌验证成功");
                        // 使用UserDetails中的权限信息，而不是从JWT中提取
                        Collection<? extends GrantedAuthority> authorities = userDetails.getAuthorities();
                        logger.info("使用UserDetails中的权限: " + authorities);
                        
                        // 创建认证令牌，使用UserDetails中的权限
                        UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                                userDetails, null, authorities);
                        authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                        
                        // 设置认证信息到SecurityContext
                        SecurityContextHolder.getContext().setAuthentication(authentication);
                        logger.info("认证信息已设置到SecurityContext: " + authentication);
                    } else {
                        logger.info("JWT令牌验证失败");
                    }
                } else {
                    logger.info("无法从令牌中获取用户名");
                }
            } catch (Exception e) {
                logger.error("无法设置用户认证: " + e.getMessage(), e);
            }
        } else if (!StringUtils.hasText(jwtToken)) {
            logger.info("请求中没有JWT令牌");
        } else {
            logger.info("SecurityContext中已存在认证信息");
        }
        
        chain.doFilter(request, response);
    }

    /**
     * 从请求中获取JWT令牌
     */
    private String getJwtFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader(tokenHeader);
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith(tokenPrefix)) {
            return bearerToken.substring(tokenPrefix.length()).trim();
        }
        return null;
    }
}