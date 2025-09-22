package com.indochina.platform.controller;

import com.indochina.platform.common.ApiResponse;
import com.indochina.platform.service.MonitorService;

import com.indochina.platform.security.SecurityUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 系统监控控制器
 * 提供系统监控相关的API接口
 */
@Slf4j
@RestController
@RequestMapping("/api/monitor")
@Tag(name = "系统监控", description = "系统监控相关接口")
public class MonitorController {

    @Autowired
    private MonitorService monitorService;



    /**
     * 获取系统概览
     */
    @GetMapping("/overview")
    @Operation(summary = "获取系统概览", description = "获取系统基本信息和快速状态")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('MONITOR_VIEW')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getSystemOverview(Authentication authentication) {
        try {
            Map<String, Object> overview = monitorService.getSystemOverview();
            

            
            return ResponseEntity.ok(ApiResponse.success(overview));
        } catch (Exception e) {
            log.error("获取系统概览失败", e);
            return ResponseEntity.ok(ApiResponse.error("获取系统概览失败: " + e.getMessage()));
        }
    }

    /**
     * 获取服务器指标
     */
    @GetMapping("/server-metrics")
    @Operation(summary = "获取服务器指标", description = "获取服务器硬件和操作系统指标")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('MONITOR_VIEW')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getServerMetrics(Authentication authentication) {
        try {
            Map<String, Object> metrics = monitorService.getServerMetrics();
            

            
            return ResponseEntity.ok(ApiResponse.success(metrics));
        } catch (Exception e) {
            log.error("获取服务器指标失败", e);
            return ResponseEntity.ok(ApiResponse.error("获取服务器指标失败: " + e.getMessage()));
        }
    }

    /**
     * 获取JVM内存信息
     */
    @GetMapping("/jvm-memory")
    @Operation(summary = "获取JVM内存信息", description = "获取JVM堆内存、非堆内存和内存池信息")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('MONITOR_VIEW')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getJvmMemoryInfo(Authentication authentication) {
        try {
            Map<String, Object> memoryInfo = monitorService.getJvmMemoryInfo();
            

            
            return ResponseEntity.ok(ApiResponse.success(memoryInfo));
        } catch (Exception e) {
            log.error("获取JVM内存信息失败", e);
            return ResponseEntity.ok(ApiResponse.error("获取JVM内存信息失败: " + e.getMessage()));
        }
    }

    /**
     * 获取CPU使用信息
     */
    @GetMapping("/cpu-usage")
    @Operation(summary = "获取CPU使用信息", description = "获取CPU使用率和负载信息")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('MONITOR_VIEW')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getCpuUsageInfo(Authentication authentication) {
        try {
            Map<String, Object> cpuInfo = monitorService.getCpuUsageInfo();
            
            
            
            return ResponseEntity.ok(ApiResponse.success(cpuInfo));
        } catch (Exception e) {
            log.error("获取CPU使用信息失败", e);
            return ResponseEntity.ok(ApiResponse.error("获取CPU使用信息失败: " + e.getMessage()));
        }
    }

    /**
     * 获取磁盘使用信息
     */
    @GetMapping("/disk-usage")
    @Operation(summary = "获取磁盘使用信息", description = "获取磁盘空间使用情况")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('MONITOR_VIEW')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getDiskUsageInfo(Authentication authentication) {
        try {
            Map<String, Object> diskInfo = monitorService.getDiskUsageInfo();
            
            
            
            return ResponseEntity.ok(ApiResponse.success(diskInfo));
        } catch (Exception e) {
            log.error("获取磁盘使用信息失败", e);
            return ResponseEntity.ok(ApiResponse.error("获取磁盘使用信息失败: " + e.getMessage()));
        }
    }

    /**
     * 获取网络信息
     */
    @GetMapping("/network")
    @Operation(summary = "获取网络信息", description = "获取网络接口和使用情况")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('MONITOR_VIEW')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getNetworkInfo(Authentication authentication) {
        try {
            Map<String, Object> networkInfo = monitorService.getNetworkInfo();
            
            
            
            return ResponseEntity.ok(ApiResponse.success(networkInfo));
        } catch (Exception e) {
            log.error("获取网络信息失败", e);
            return ResponseEntity.ok(ApiResponse.error("获取网络信息失败: " + e.getMessage()));
        }
    }

    /**
     * 获取数据库连接池状态
     */
    @GetMapping("/database-pool")
    @Operation(summary = "获取数据库连接池状态", description = "获取数据库连接池使用情况")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('MONITOR_VIEW')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getDatabasePoolStatus(Authentication authentication) {
        try {
            Map<String, Object> poolStatus = monitorService.getDatabasePoolStatus();
            
            
            
            return ResponseEntity.ok(ApiResponse.success(poolStatus));
        } catch (Exception e) {
            log.error("获取数据库连接池状态失败", e);
            return ResponseEntity.ok(ApiResponse.error("获取数据库连接池状态失败: " + e.getMessage()));
        }
    }

    /**
     * 获取缓存使用信息
     */
    @GetMapping("/cache-usage")
    @Operation(summary = "获取缓存使用信息", description = "获取缓存使用情况和统计")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('MONITOR_VIEW')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getCacheUsageInfo(Authentication authentication) {
        try {
            Map<String, Object> cacheInfo = monitorService.getCacheUsageInfo();
            
            
            
            return ResponseEntity.ok(ApiResponse.success(cacheInfo));
        } catch (Exception e) {
            log.error("获取缓存使用信息失败", e);
            return ResponseEntity.ok(ApiResponse.error("获取缓存使用信息失败: " + e.getMessage()));
        }
    }

    /**
     * 获取在线用户统计
     */
    @GetMapping("/online-users")
    @Operation(summary = "获取在线用户统计", description = "获取当前在线用户数量和会话信息")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('MONITOR_VIEW')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getOnlineUserStats(Authentication authentication) {
        try {
            Map<String, Object> userStats = monitorService.getOnlineUserStats();
            
            
            
            return ResponseEntity.ok(ApiResponse.success(userStats));
        } catch (Exception e) {
            log.error("获取在线用户统计失败", e);
            return ResponseEntity.ok(ApiResponse.error("获取在线用户统计失败: " + e.getMessage()));
        }
    }

    /**
     * 获取系统负载信息
     */
    @GetMapping("/system-load")
    @Operation(summary = "获取系统负载信息", description = "获取系统负载平均值")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('MONITOR_VIEW')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getSystemLoadInfo(Authentication authentication) {
        try {
            Map<String, Object> loadInfo = monitorService.getSystemLoadInfo();
            
            
            
            return ResponseEntity.ok(ApiResponse.success(loadInfo));
        } catch (Exception e) {
            log.error("获取系统负载信息失败", e);
            return ResponseEntity.ok(ApiResponse.error("获取系统负载信息失败: " + e.getMessage()));
        }
    }

    /**
     * 获取线程信息
     */
    @GetMapping("/thread-info")
    @Operation(summary = "获取线程信息", description = "获取JVM线程使用情况")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('MONITOR_VIEW')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getThreadInfo(Authentication authentication) {
        try {
            Map<String, Object> threadInfo = monitorService.getThreadInfo();
            
            
            
            return ResponseEntity.ok(ApiResponse.success(threadInfo));
        } catch (Exception e) {
            log.error("获取线程信息失败", e);
            return ResponseEntity.ok(ApiResponse.error("获取线程信息失败: " + e.getMessage()));
        }
    }

    /**
     * 获取垃圾回收信息
     */
    @GetMapping("/gc-info")
    @Operation(summary = "获取垃圾回收信息", description = "获取JVM垃圾回收统计")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('MONITOR_VIEW')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getGarbageCollectionInfo(Authentication authentication) {
        try {
            Map<String, Object> gcInfo = monitorService.getGarbageCollectionInfo();
            
            
            
            return ResponseEntity.ok(ApiResponse.success(gcInfo));
        } catch (Exception e) {
            log.error("获取垃圾回收信息失败", e);
            return ResponseEntity.ok(ApiResponse.error("获取垃圾回收信息失败: " + e.getMessage()));
        }
    }

    /**
     * 获取历史性能数据
     */
    @GetMapping("/historical-metrics")
    @Operation(summary = "获取历史性能数据", description = "获取指定时间范围内的历史性能指标")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('MONITOR_VIEW')")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getHistoricalMetrics(
            @Parameter(description = "开始时间") @RequestParam(required = false) 
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @Parameter(description = "结束时间") @RequestParam(required = false) 
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime,
            @Parameter(description = "指标类型") @RequestParam String metricType,
            Authentication authentication) {
        try {
            List<Map<String, Object>> metrics = monitorService.getHistoricalMetrics(startTime, endTime, metricType);
            
            
            
            return ResponseEntity.ok(ApiResponse.success(metrics));
        } catch (Exception e) {
            log.error("获取历史性能数据失败", e);
            return ResponseEntity.ok(ApiResponse.error("获取历史性能数据失败: " + e.getMessage()));
        }
    }

    /**
     * 获取健康检查结果
     */
    @GetMapping("/health-check")
    @Operation(summary = "获取健康检查结果", description = "获取系统各组件健康状态")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('MONITOR_VIEW')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getHealthCheckResults(Authentication authentication) {
        try {
            Map<String, Object> healthCheck = monitorService.getHealthCheckResults();
            
            
            
            return ResponseEntity.ok(ApiResponse.success(healthCheck));
        } catch (Exception e) {
            log.error("获取健康检查结果失败", e);
            return ResponseEntity.ok(ApiResponse.error("获取健康检查结果失败: " + e.getMessage()));
        }
    }

    /**
     * 获取应用配置信息
     */
    @GetMapping("/app-config")
    @Operation(summary = "获取应用配置信息", description = "获取应用程序配置和系统属性")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('MONITOR_VIEW')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getApplicationConfig(Authentication authentication) {
        try {
            Map<String, Object> config = monitorService.getApplicationConfig();
            
            
            
            return ResponseEntity.ok(ApiResponse.success(config));
        } catch (Exception e) {
            log.error("获取应用配置信息失败", e);
            return ResponseEntity.ok(ApiResponse.error("获取应用配置信息失败: " + e.getMessage()));
        }
    }

    /**
     * 获取系统环境信息
     */
    @GetMapping("/system-env")
    @Operation(summary = "获取系统环境信息", description = "获取系统环境变量")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('MONITOR_VIEW')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getSystemEnvironment(Authentication authentication) {
        try {
            Map<String, Object> environment = monitorService.getSystemEnvironment();
            
            
            
            return ResponseEntity.ok(ApiResponse.success(environment));
        } catch (Exception e) {
            log.error("获取系统环境信息失败", e);
            return ResponseEntity.ok(ApiResponse.error("获取系统环境信息失败: " + e.getMessage()));
        }
    }

    /**
     * 获取错误日志统计
     */
    @GetMapping("/error-log-stats")
    @Operation(summary = "获取错误日志统计", description = "获取指定时间内的错误日志统计")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('MONITOR_VIEW')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getErrorLogStats(
            @Parameter(description = "统计小时数") @RequestParam(defaultValue = "24") int hours,
            Authentication authentication) {
        try {
            Map<String, Object> stats = monitorService.getErrorLogStats(hours);
            
            
            
            return ResponseEntity.ok(ApiResponse.success(stats));
        } catch (Exception e) {
            log.error("获取错误日志统计失败", e);
            return ResponseEntity.ok(ApiResponse.error("获取错误日志统计失败: " + e.getMessage()));
        }
    }

    /**
     * 获取API调用统计
     */
    @GetMapping("/api-call-stats")
    @Operation(summary = "获取API调用统计", description = "获取指定时间内的API调用统计")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('MONITOR_VIEW')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getApiCallStats(
            @Parameter(description = "统计小时数") @RequestParam(defaultValue = "24") int hours,
            Authentication authentication) {
        try {
            Map<String, Object> stats = monitorService.getApiCallStats(hours);
            
            
            
            return ResponseEntity.ok(ApiResponse.success(stats));
        } catch (Exception e) {
            log.error("获取API调用统计失败", e);
            return ResponseEntity.ok(ApiResponse.error("获取API调用统计失败: " + e.getMessage()));
        }
    }

    /**
     * 获取慢查询统计
     */
    @GetMapping("/slow-query-stats")
    @Operation(summary = "获取慢查询统计", description = "获取指定时间内的数据库慢查询统计")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('MONITOR_VIEW')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getSlowQueryStats(
            @Parameter(description = "统计小时数") @RequestParam(defaultValue = "24") int hours,
            Authentication authentication) {
        try {
            Map<String, Object> stats = monitorService.getSlowQueryStats(hours);
            
            
            
            return ResponseEntity.ok(ApiResponse.success(stats));
        } catch (Exception e) {
            log.error("获取慢查询统计失败", e);
            return ResponseEntity.ok(ApiResponse.error("获取慢查询统计失败: " + e.getMessage()));
        }
    }

    /**
     * 获取用户活跃度统计
     */
    @GetMapping("/user-activity-stats")
    @Operation(summary = "获取用户活跃度统计", description = "获取指定天数内的用户活跃度统计")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('MONITOR_VIEW')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getUserActivityStats(
            @Parameter(description = "统计天数") @RequestParam(defaultValue = "7") int days,
            Authentication authentication) {
        try {
            Map<String, Object> stats = monitorService.getUserActivityStats(days);
            
            
            
            return ResponseEntity.ok(ApiResponse.success(stats));
        } catch (Exception e) {
            log.error("获取用户活跃度统计失败", e);
            return ResponseEntity.ok(ApiResponse.error("获取用户活跃度统计失败: " + e.getMessage()));
        }
    }

    /**
     * 获取系统告警信息
     */
    @GetMapping("/alerts")
    @Operation(summary = "获取系统告警信息", description = "获取当前系统告警列表")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('MONITOR_VIEW')")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getSystemAlerts(Authentication authentication) {
        try {
            List<Map<String, Object>> alerts = monitorService.getSystemAlerts();
            
            
            
            return ResponseEntity.ok(ApiResponse.success(alerts));
        } catch (Exception e) {
            log.error("获取系统告警信息失败", e);
            return ResponseEntity.ok(ApiResponse.error("获取系统告警信息失败: " + e.getMessage()));
        }
    }

    /**
     * 创建系统告警
     */
    @PostMapping("/alerts")
    @Operation(summary = "创建系统告警", description = "手动创建系统告警")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('MONITOR_MANAGE')")
    public ResponseEntity<ApiResponse<Boolean>> createAlert(
            @Parameter(description = "告警类型") @RequestParam String alertType,
            @Parameter(description = "告警级别") @RequestParam String level,
            @Parameter(description = "告警消息") @RequestParam String message,
            @Parameter(description = "详细信息") @RequestParam(required = false) String details,
            Authentication authentication) {
        try {
            boolean success = monitorService.createAlert(alertType, level, message, details);
            
            
            
            return ResponseEntity.ok(ApiResponse.success(success));
        } catch (Exception e) {
            log.error("创建系统告警失败", e);
            return ResponseEntity.ok(ApiResponse.error("创建系统告警失败: " + e.getMessage()));
        }
    }

    /**
     * 清除系统告警
     */
    @DeleteMapping("/alerts")
    @Operation(summary = "清除系统告警", description = "清除指定的系统告警")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('MONITOR_MANAGE')")
    public ResponseEntity<ApiResponse<Boolean>> clearAlerts(
            @Parameter(description = "告警ID列表") @RequestBody List<Long> alertIds,
            Authentication authentication) {
        try {
            boolean success = monitorService.clearAlerts(alertIds);
            
            
            
            return ResponseEntity.ok(ApiResponse.success(success));
        } catch (Exception e) {
            log.error("清除系统告警失败", e);
            return ResponseEntity.ok(ApiResponse.error("清除系统告警失败: " + e.getMessage()));
        }
    }

    /**
     * 设置监控阈值
     */
    @PostMapping("/thresholds")
    @Operation(summary = "设置监控阈值", description = "设置系统监控指标的告警阈值")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('MONITOR_MANAGE')")
    public ResponseEntity<ApiResponse<Boolean>> setMonitorThreshold(
            @Parameter(description = "指标类型") @RequestParam String metricType,
            @Parameter(description = "警告阈值") @RequestParam double warningThreshold,
            @Parameter(description = "严重阈值") @RequestParam double criticalThreshold,
            Authentication authentication) {
        try {
            Long currentUserId = null;
            if (authentication != null) {
                // 这里需要根据实际情况获取用户ID
                currentUserId = 1L; // 临时使用固定值
            }
            
            boolean success = monitorService.setMonitorThreshold(metricType, warningThreshold, criticalThreshold, currentUserId);
            
            
            
            return ResponseEntity.ok(ApiResponse.success(success));
        } catch (Exception e) {
            log.error("设置监控阈值失败", e);
            return ResponseEntity.ok(ApiResponse.error("设置监控阈值失败: " + e.getMessage()));
        }
    }

    /**
     * 获取监控阈值
     */
    @GetMapping("/thresholds")
    @Operation(summary = "获取监控阈值", description = "获取当前设置的监控阈值")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('MONITOR_VIEW')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getMonitorThresholds(Authentication authentication) {
        try {
            Map<String, Object> thresholds = monitorService.getMonitorThresholds();
            
            
            
            return ResponseEntity.ok(ApiResponse.success(thresholds));
        } catch (Exception e) {
            log.error("获取监控阈值失败", e);
            return ResponseEntity.ok(ApiResponse.error("获取监控阈值失败: " + e.getMessage()));
        }
    }

    /**
     * 执行系统诊断
     */
    @PostMapping("/diagnosis")
    @Operation(summary = "执行系统诊断", description = "执行系统健康诊断并给出建议")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('MONITOR_MANAGE')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> performSystemDiagnosis(Authentication authentication) {
        try {
            Map<String, Object> diagnosis = monitorService.performSystemDiagnosis();
            
            
            
            return ResponseEntity.ok(ApiResponse.success(diagnosis));
        } catch (Exception e) {
            log.error("执行系统诊断失败", e);
            return ResponseEntity.ok(ApiResponse.error("执行系统诊断失败: " + e.getMessage()));
        }
    }

    /**
     * 获取资源使用趋势
     */
    @GetMapping("/resource-trend")
    @Operation(summary = "获取资源使用趋势", description = "获取系统资源使用趋势分析")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('MONITOR_VIEW')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getResourceUsageTrend(
            @Parameter(description = "分析小时数") @RequestParam(defaultValue = "24") int hours,
            Authentication authentication) {
        try {
            Map<String, Object> trend = monitorService.getResourceUsageTrend(hours);
            
            
            
            return ResponseEntity.ok(ApiResponse.success(trend));
        } catch (Exception e) {
            log.error("获取资源使用趋势失败", e);
            return ResponseEntity.ok(ApiResponse.error("获取资源使用趋势失败: " + e.getMessage()));
        }
    }

    /**
     * 获取数据库性能指标
     */
    @GetMapping("/database-performance")
    @Operation(summary = "获取数据库性能指标", description = "获取数据库性能相关指标")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('MONITOR_VIEW')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getDatabasePerformanceMetrics(Authentication authentication) {
        try {
            Map<String, Object> metrics = monitorService.getDatabasePerformanceMetrics();
            
            
            
            return ResponseEntity.ok(ApiResponse.success(metrics));
        } catch (Exception e) {
            log.error("获取数据库性能指标失败", e);
            return ResponseEntity.ok(ApiResponse.error("获取数据库性能指标失败: " + e.getMessage()));
        }
    }

    /**
     * 获取应用启动信息
     */
    @GetMapping("/startup-info")
    @Operation(summary = "获取应用启动信息", description = "获取应用程序启动相关信息")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('MONITOR_VIEW')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getApplicationStartupInfo(Authentication authentication) {
        try {
            Map<String, Object> startupInfo = monitorService.getApplicationStartupInfo();
            
            
            
            return ResponseEntity.ok(ApiResponse.success(startupInfo));
        } catch (Exception e) {
            log.error("获取应用启动信息失败", e);
            return ResponseEntity.ok(ApiResponse.error("获取应用启动信息失败: " + e.getMessage()));
        }
    }

    /**
     * 获取系统版本信息
     */
    @GetMapping("/version-info")
    @Operation(summary = "获取系统版本信息", description = "获取系统和组件版本信息")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('MONITOR_VIEW')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getSystemVersionInfo(Authentication authentication) {
        try {
            Map<String, Object> versionInfo = monitorService.getSystemVersionInfo();
            
            
            
            return ResponseEntity.ok(ApiResponse.success(versionInfo));
        } catch (Exception e) {
            log.error("获取系统版本信息失败", e);
            return ResponseEntity.ok(ApiResponse.error("获取系统版本信息失败: " + e.getMessage()));
        }
    }

    /**
     * 获取实时监控数据
     */
    @GetMapping("/realtime-metrics")
    @Operation(summary = "获取实时监控数据", description = "获取当前实时系统监控指标")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('MONITOR_VIEW')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getRealTimeMetrics(Authentication authentication) {
        try {
            Map<String, Object> metrics = monitorService.getRealTimeMetrics();
            
            // 实时数据查询不记录日志，避免日志过多
            
            return ResponseEntity.ok(ApiResponse.success(metrics));
        } catch (Exception e) {
            log.error("获取实时监控数据失败", e);
            return ResponseEntity.ok(ApiResponse.error("获取实时监控数据失败: " + e.getMessage()));
        }
    }

    /**
     * 导出监控报告
     */
    @PostMapping("/export-report")
    @Operation(summary = "导出监控报告", description = "导出指定时间范围的监控报告")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('MONITOR_EXPORT')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> exportMonitorReport(
            @Parameter(description = "开始时间") @RequestParam 
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @Parameter(description = "结束时间") @RequestParam 
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime,
            @Parameter(description = "报告类型") @RequestParam String reportType,
            Authentication authentication) {
        try {
            Map<String, Object> result = monitorService.exportMonitorReport(startTime, endTime, reportType);
            
            
            
            return ResponseEntity.ok(ApiResponse.success(result));
        } catch (Exception e) {
            log.error("导出监控报告失败", e);
            return ResponseEntity.ok(ApiResponse.error("导出监控报告失败: " + e.getMessage()));
        }
    }

    /**
     * 获取容量规划建议
     */
    @GetMapping("/capacity-planning")
    @Operation(summary = "获取容量规划建议", description = "基于当前使用情况给出容量规划建议")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('MONITOR_VIEW')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getCapacityPlanningAdvice(Authentication authentication) {
        try {
            Map<String, Object> advice = monitorService.getCapacityPlanningAdvice();
            
            
            
            return ResponseEntity.ok(ApiResponse.success(advice));
        } catch (Exception e) {
            log.error("获取容量规划建议失败", e);
            return ResponseEntity.ok(ApiResponse.error("获取容量规划建议失败: " + e.getMessage()));
        }
    }

    /**
     * 获取性能优化建议
     */
    @GetMapping("/performance-advice")
    @Operation(summary = "获取性能优化建议", description = "获取系统性能优化建议")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('MONITOR_VIEW')")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getPerformanceOptimizationAdvice(Authentication authentication) {
        try {
            List<Map<String, Object>> advice = monitorService.getPerformanceOptimizationAdvice();
            
            
            
            return ResponseEntity.ok(ApiResponse.success(advice));
        } catch (Exception e) {
            log.error("获取性能优化建议失败", e);
            return ResponseEntity.ok(ApiResponse.error("获取性能优化建议失败: " + e.getMessage()));
        }
    }

    /**
     * 记录性能指标
     */
    @PostMapping("/metrics")
    @Operation(summary = "记录性能指标", description = "手动记录系统性能指标")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('MONITOR_MANAGE')")
    public ResponseEntity<ApiResponse<Boolean>> recordMetric(
            @Parameter(description = "指标类型") @RequestParam String metricType,
            @Parameter(description = "指标值") @RequestParam double value,
            @Parameter(description = "时间戳") @RequestParam(required = false) 
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime timestamp,
            Authentication authentication) {
        try {
            boolean success = monitorService.recordMetric(metricType, value, timestamp);
            
            
            
            return ResponseEntity.ok(ApiResponse.success(success));
        } catch (Exception e) {
            log.error("记录性能指标失败", e);
            return ResponseEntity.ok(ApiResponse.error("记录性能指标失败: " + e.getMessage()));
        }
    }

    /**
     * 清理历史监控数据
     */
    @DeleteMapping("/historical-data")
    @Operation(summary = "清理历史监控数据", description = "清理指定保留天数之前的历史监控数据")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('MONITOR_MANAGE')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> cleanHistoricalData(
            @Parameter(description = "保留天数") @RequestParam(defaultValue = "30") int retentionDays,
            Authentication authentication) {
        try {
            Map<String, Object> result = monitorService.cleanHistoricalData(retentionDays);
            
            
            
            return ResponseEntity.ok(ApiResponse.success(result));
        } catch (Exception e) {
            log.error("清理历史监控数据失败", e);
            return ResponseEntity.ok(ApiResponse.error("清理历史监控数据失败: " + e.getMessage()));
        }
    }
}