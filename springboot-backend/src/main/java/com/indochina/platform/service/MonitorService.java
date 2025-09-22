package com.indochina.platform.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 系统监控服务接口
 */
public interface MonitorService {

    /**
     * 获取系统概览信息
     * @return 系统概览数据
     */
    Map<String, Object> getSystemOverview();

    /**
     * 获取服务器性能指标
     * @return 性能指标数据
     */
    Map<String, Object> getServerMetrics();

    /**
     * 获取JVM内存使用情况
     * @return JVM内存信息
     */
    Map<String, Object> getJvmMemoryInfo();

    /**
     * 获取系统CPU使用情况
     * @return CPU使用信息
     */
    Map<String, Object> getCpuUsageInfo();

    /**
     * 获取磁盘使用情况
     * @return 磁盘使用信息
     */
    Map<String, Object> getDiskUsageInfo();

    /**
     * 获取网络使用情况
     * @return 网络使用信息
     */
    Map<String, Object> getNetworkInfo();

    /**
     * 获取数据库连接池状态
     * @return 连接池状态信息
     */
    Map<String, Object> getDatabasePoolStatus();

    /**
     * 获取缓存使用情况
     * @return 缓存使用信息
     */
    Map<String, Object> getCacheUsageInfo();

    /**
     * 获取在线用户统计
     * @return 在线用户信息
     */
    Map<String, Object> getOnlineUserStats();

    /**
     * 获取系统负载信息
     * @return 系统负载数据
     */
    Map<String, Object> getSystemLoadInfo();

    /**
     * 获取应用线程信息
     * @return 线程信息
     */
    Map<String, Object> getThreadInfo();

    /**
     * 获取垃圾回收信息
     * @return GC信息
     */
    Map<String, Object> getGarbageCollectionInfo();

    /**
     * 获取历史性能数据
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @param metricType 指标类型（cpu, memory, disk等）
     * @return 历史数据列表
     */
    List<Map<String, Object>> getHistoricalMetrics(LocalDateTime startTime, LocalDateTime endTime, String metricType);

    /**
     * 获取系统健康检查结果
     * @return 健康检查结果
     */
    Map<String, Object> getHealthCheckResults();

    /**
     * 获取应用配置信息
     * @return 配置信息
     */
    Map<String, Object> getApplicationConfig();

    /**
     * 获取系统环境信息
     * @return 环境信息
     */
    Map<String, Object> getSystemEnvironment();

    /**
     * 获取错误日志统计
     * @param hours 统计小时数
     * @return 错误统计信息
     */
    Map<String, Object> getErrorLogStats(int hours);

    /**
     * 获取API调用统计
     * @param hours 统计小时数
     * @return API调用统计
     */
    Map<String, Object> getApiCallStats(int hours);

    /**
     * 获取慢查询统计
     * @param hours 统计小时数
     * @return 慢查询统计
     */
    Map<String, Object> getSlowQueryStats(int hours);

    /**
     * 获取用户活跃度统计
     * @param days 统计天数
     * @return 用户活跃度数据
     */
    Map<String, Object> getUserActivityStats(int days);

    /**
     * 获取系统告警信息
     * @return 告警信息列表
     */
    List<Map<String, Object>> getSystemAlerts();

    /**
     * 创建系统告警
     * @param alertType 告警类型
     * @param level 告警级别
     * @param message 告警消息
     * @param details 详细信息
     * @return 创建结果
     */
    boolean createAlert(String alertType, String level, String message, String details);

    /**
     * 清除已处理的告警
     * @param alertIds 告警ID列表
     * @return 清除结果
     */
    boolean clearAlerts(List<Long> alertIds);

    /**
     * 设置监控阈值
     * @param metricType 指标类型
     * @param warningThreshold 警告阈值
     * @param criticalThreshold 严重阈值
     * @param currentUserId 当前用户ID
     * @return 设置结果
     */
    boolean setMonitorThreshold(String metricType, double warningThreshold, double criticalThreshold, Long currentUserId);

    /**
     * 获取监控阈值配置
     * @return 阈值配置信息
     */
    Map<String, Object> getMonitorThresholds();

    /**
     * 执行系统诊断
     * @return 诊断结果
     */
    Map<String, Object> performSystemDiagnosis();

    /**
     * 获取系统资源使用趋势
     * @param hours 统计小时数
     * @return 趋势数据
     */
    Map<String, Object> getResourceUsageTrend(int hours);

    /**
     * 获取数据库性能指标
     * @return 数据库性能数据
     */
    Map<String, Object> getDatabasePerformanceMetrics();

    /**
     * 获取应用启动信息
     * @return 启动信息
     */
    Map<String, Object> getApplicationStartupInfo();

    /**
     * 获取系统版本信息
     * @return 版本信息
     */
    Map<String, Object> getSystemVersionInfo();

    /**
     * 获取实时监控数据
     * @return 实时数据
     */
    Map<String, Object> getRealTimeMetrics();

    /**
     * 导出监控报告
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @param reportType 报告类型
     * @return 导出结果
     */
    Map<String, Object> exportMonitorReport(LocalDateTime startTime, LocalDateTime endTime, String reportType);

    /**
     * 获取系统容量规划建议
     * @return 容量规划建议
     */
    Map<String, Object> getCapacityPlanningAdvice();

    /**
     * 获取性能优化建议
     * @return 优化建议
     */
    List<Map<String, Object>> getPerformanceOptimizationAdvice();

    /**
     * 记录性能指标
     * @param metricType 指标类型
     * @param value 指标值
     * @param timestamp 时间戳
     * @return 记录结果
     */
    boolean recordMetric(String metricType, double value, LocalDateTime timestamp);

    /**
     * 清理历史监控数据
     * @param retentionDays 保留天数
     * @return 清理结果
     */
    Map<String, Object> cleanHistoricalData(int retentionDays);
}