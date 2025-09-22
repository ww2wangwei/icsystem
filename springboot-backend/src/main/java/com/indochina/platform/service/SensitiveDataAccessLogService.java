package com.indochina.platform.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.indochina.platform.entity.SensitiveDataAccessLog;

import jakarta.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 敏感信息访问日志服务接口
 * 
 * @author System
 * @since 2024-01-01
 */
public interface SensitiveDataAccessLogService extends IService<SensitiveDataAccessLog> {

    /**
     * 记录敏感信息访问日志
     * 
     * @param userId 访问用户ID
     * @param username 访问用户名
     * @param userRole 用户角色
     * @param dataType 数据类型
     * @param dataId 数据ID
     * @param dataOwnerUserId 数据拥有者ID
     * @param sensitiveFields 访问的敏感字段
     * @param accessType 访问方式
     * @param accessResult 访问结果
     * @param request HTTP请求对象（用于获取IP和User-Agent）
     * @param remark 备注信息
     * @return 是否记录成功
     */
    boolean logSensitiveDataAccess(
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
    );

    /**
     * 记录敏感信息访问日志（简化版本）
     * 
     * @param userId 访问用户ID
     * @param username 访问用户名
     * @param userRole 用户角色
     * @param dataType 数据类型
     * @param dataId 数据ID
     * @param accessType 访问方式
     * @param accessResult 访问结果
     * @param request HTTP请求对象
     * @return 是否记录成功
     */
    boolean logSensitiveDataAccess(
            Long userId,
            String username,
            String userRole,
            String dataType,
            Long dataId,
            String accessType,
            String accessResult,
            HttpServletRequest request
    );

    /**
     * 根据用户ID和时间范围查询访问日志
     * 
     * @param userId 用户ID
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 访问日志列表
     */
    List<SensitiveDataAccessLog> getAccessLogsByUserAndTime(
            Long userId,
            LocalDateTime startTime,
            LocalDateTime endTime
    );

    /**
     * 根据数据类型和数据ID查询访问日志
     * 
     * @param dataType 数据类型
     * @param dataId 数据ID
     * @return 访问日志列表
     */
    List<SensitiveDataAccessLog> getAccessLogsByData(String dataType, Long dataId);

    /**
     * 统计用户访问敏感信息的次数
     * 
     * @param userId 用户ID
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 访问次数统计
     */
    Map<String, Object> countUserAccess(Long userId, LocalDateTime startTime, LocalDateTime endTime);

    /**
     * 统计各数据类型的访问情况
     * 
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 数据类型访问统计
     */
    List<Map<String, Object>> countAccessByDataType(LocalDateTime startTime, LocalDateTime endTime);

    /**
     * 获取最近的访问日志
     * 
     * @param limit 限制数量
     * @return 最近访问日志列表
     */
    List<SensitiveDataAccessLog> getRecentAccessLogs(int limit);

    /**
     * 从HTTP请求中获取客户端IP地址
     * 
     * @param request HTTP请求对象
     * @return 客户端IP地址
     */
    String getClientIpAddress(HttpServletRequest request);

    /**
     * 从HTTP请求中获取User-Agent信息
     * 
     * @param request HTTP请求对象
     * @return User-Agent信息
     */
    String getUserAgent(HttpServletRequest request);
}