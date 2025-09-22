package com.indochina.platform.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.indochina.platform.entity.SensitiveDataAccessLog;
import com.indochina.platform.mapper.SensitiveDataAccessLogMapper;
import com.indochina.platform.service.SensitiveDataAccessLogService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import jakarta.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 敏感信息访问日志服务实现类
 * 
 * @author System
 * @since 2024-01-01
 */
@Slf4j
@Service
public class SensitiveDataAccessLogServiceImpl 
        extends ServiceImpl<SensitiveDataAccessLogMapper, SensitiveDataAccessLog> 
        implements SensitiveDataAccessLogService {

    @Override
    public boolean logSensitiveDataAccess(
            Long userId,
            String username,
            String userRole,
            String dataType,
            Long dataId,
            Long dataOwnerUserId,
            String sensitiveFields,
            String accessType,
            String accessResult,
            HttpServletRequest request,
            String remark
    ) {
        try {
            SensitiveDataAccessLog accessLog = new SensitiveDataAccessLog();
            accessLog.setUserId(userId);
            accessLog.setUsername(username);
            accessLog.setUserRole(userRole);
            accessLog.setDataType(dataType);
            accessLog.setDataId(dataId);
            accessLog.setDataOwnerUserId(dataOwnerUserId);
            accessLog.setSensitiveFields(sensitiveFields);
            accessLog.setAccessType(accessType);
            accessLog.setAccessResult(accessResult);
            accessLog.setRemark(remark);
            
            // 从请求中获取IP地址和User-Agent
            if (request != null) {
                accessLog.setIpAddress(getClientIpAddress(request));
                accessLog.setUserAgent(getUserAgent(request));
            }
            
            // 设置创建时间
            accessLog.setCreateTime(LocalDateTime.now());
            accessLog.setUpdateTime(LocalDateTime.now());
            
            boolean result = save(accessLog);
            
            if (result) {
                log.info("敏感信息访问日志记录成功: 用户[{}]{}访问{}数据[ID:{}], 结果:{}", 
                        username, accessType, dataType, dataId, accessResult);
            } else {
                log.error("敏感信息访问日志记录失败: 用户[{}]{}访问{}数据[ID:{}]", 
                        username, accessType, dataType, dataId);
            }
            
            return result;
        } catch (Exception e) {
            log.error("记录敏感信息访问日志时发生异常: 用户[{}]{}访问{}数据[ID:{}]", 
                    username, accessType, dataType, dataId, e);
            return false;
        }
    }

    @Override
    public boolean logSensitiveDataAccess(
            Long userId,
            String username,
            String userRole,
            String dataType,
            Long dataId,
            String accessType,
            String accessResult,
            HttpServletRequest request
    ) {
        return logSensitiveDataAccess(
                userId, username, userRole, dataType, dataId, null,
                null, accessType, accessResult, request, null
        );
    }

    @Override
    public List<SensitiveDataAccessLog> getAccessLogsByUserAndTime(
            Long userId,
            LocalDateTime startTime,
            LocalDateTime endTime
    ) {
        try {
            return baseMapper.selectByUserIdAndTimeRange(userId, startTime, endTime);
        } catch (Exception e) {
            log.error("查询用户访问日志时发生异常: userId={}, startTime={}, endTime={}", 
                    userId, startTime, endTime, e);
            return List.of();
        }
    }

    @Override
    public List<SensitiveDataAccessLog> getAccessLogsByData(String dataType, Long dataId) {
        try {
            return baseMapper.selectByDataTypeAndId(dataType, dataId);
        } catch (Exception e) {
            log.error("查询数据访问日志时发生异常: dataType={}, dataId={}", dataType, dataId, e);
            return List.of();
        }
    }

    @Override
    public Map<String, Object> countUserAccess(
            Long userId,
            LocalDateTime startTime,
            LocalDateTime endTime
    ) {
        try {
            return baseMapper.countAccessByUserId(userId, startTime, endTime);
        } catch (Exception e) {
            log.error("统计用户访问次数时发生异常: userId={}, startTime={}, endTime={}", 
                    userId, startTime, endTime, e);
            return Map.of();
        }
    }

    @Override
    public List<Map<String, Object>> countAccessByDataType(
            LocalDateTime startTime,
            LocalDateTime endTime
    ) {
        try {
            return baseMapper.countAccessByDataType(startTime, endTime);
        } catch (Exception e) {
            log.error("统计数据类型访问情况时发生异常: startTime={}, endTime={}", startTime, endTime, e);
            return List.of();
        }
    }

    @Override
    public List<SensitiveDataAccessLog> getRecentAccessLogs(int limit) {
        try {
            return baseMapper.selectRecentAccess(limit);
        } catch (Exception e) {
            log.error("查询最近访问日志时发生异常: limit={}", limit, e);
            return List.of();
        }
    }

    @Override
    public String getClientIpAddress(HttpServletRequest request) {
        if (request == null) {
            return "unknown";
        }
        
        String ip = request.getHeader("X-Forwarded-For");
        if (StringUtils.hasText(ip) && !"unknown".equalsIgnoreCase(ip)) {
            // 多次反向代理后会有多个IP值，第一个为真实IP
            int index = ip.indexOf(',');
            if (index != -1) {
                return ip.substring(0, index);
            } else {
                return ip;
            }
        }
        
        ip = request.getHeader("X-Real-IP");
        if (StringUtils.hasText(ip) && !"unknown".equalsIgnoreCase(ip)) {
            return ip;
        }
        
        ip = request.getHeader("Proxy-Client-IP");
        if (StringUtils.hasText(ip) && !"unknown".equalsIgnoreCase(ip)) {
            return ip;
        }
        
        ip = request.getHeader("WL-Proxy-Client-IP");
        if (StringUtils.hasText(ip) && !"unknown".equalsIgnoreCase(ip)) {
            return ip;
        }
        
        ip = request.getHeader("HTTP_CLIENT_IP");
        if (StringUtils.hasText(ip) && !"unknown".equalsIgnoreCase(ip)) {
            return ip;
        }
        
        ip = request.getHeader("HTTP_X_FORWARDED_FOR");
        if (StringUtils.hasText(ip) && !"unknown".equalsIgnoreCase(ip)) {
            return ip;
        }
        
        return request.getRemoteAddr();
    }

    @Override
    public String getUserAgent(HttpServletRequest request) {
        if (request == null) {
            return "unknown";
        }
        
        String userAgent = request.getHeader("User-Agent");
        if (!StringUtils.hasText(userAgent)) {
            return "unknown";
        }
        
        // 限制User-Agent长度，避免过长的字符串
        if (userAgent.length() > 500) {
            return userAgent.substring(0, 500);
        }
        
        return userAgent;
    }
}