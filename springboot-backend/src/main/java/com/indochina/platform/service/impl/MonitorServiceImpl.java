package com.indochina.platform.service.impl;

import com.indochina.platform.service.MonitorService;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.sql.DataSource;
import java.io.File;
import java.lang.management.*;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 系统监控服务实现类
 */
@Slf4j
@Service
public class MonitorServiceImpl implements MonitorService {

    @Autowired
    private DataSource dataSource;



    // 系统告警存储
    private final List<Map<String, Object>> systemAlerts = Collections.synchronizedList(new ArrayList<>());
    
    // 监控阈值配置
    private final Map<String, Map<String, Double>> monitorThresholds = new ConcurrentHashMap<>();
    
    // 历史指标数据存储（简单内存存储，生产环境建议使用时序数据库）
    private final Map<String, List<Map<String, Object>>> historicalMetrics = new ConcurrentHashMap<>();

    @Override
    public Map<String, Object> getSystemOverview() {
        Map<String, Object> overview = new HashMap<>();
        
        try {
            // 系统基本信息
            overview.put("systemName", "Indochina Platform");
            overview.put("version", "1.0.0");
            overview.put("uptime", getSystemUptime());
            overview.put("currentTime", LocalDateTime.now());
            
            // 快速状态检查
            overview.put("cpuUsage", getCpuUsage());
            overview.put("memoryUsage", getMemoryUsage());
            overview.put("diskUsage", getDiskUsage());
            overview.put("onlineUsers", getOnlineUserCount());
            overview.put("totalAlerts", systemAlerts.size());
            overview.put("systemHealth", getSystemHealthStatus());
            
        } catch (Exception e) {
            log.error("获取系统概览失败", e);
            overview.put("error", "获取系统概览失败: " + e.getMessage());
        }
        
        return overview;
    }

    @Override
    public Map<String, Object> getServerMetrics() {
        Map<String, Object> metrics = new HashMap<>();
        
        try {
            OperatingSystemMXBean osBean = ManagementFactory.getOperatingSystemMXBean();
            
            metrics.put("osName", osBean.getName());
            metrics.put("osVersion", osBean.getVersion());
            metrics.put("osArch", osBean.getArch());
            metrics.put("availableProcessors", osBean.getAvailableProcessors());
            metrics.put("systemLoadAverage", osBean.getSystemLoadAverage());
            
            // 如果是com.sun.management.OperatingSystemMXBean，可以获取更多信息
            if (osBean instanceof com.sun.management.OperatingSystemMXBean) {
                com.sun.management.OperatingSystemMXBean sunOsBean = 
                    (com.sun.management.OperatingSystemMXBean) osBean;
                
                metrics.put("totalPhysicalMemory", sunOsBean.getTotalPhysicalMemorySize());
                metrics.put("freePhysicalMemory", sunOsBean.getFreePhysicalMemorySize());
                metrics.put("totalSwapSpace", sunOsBean.getTotalSwapSpaceSize());
                metrics.put("freeSwapSpace", sunOsBean.getFreeSwapSpaceSize());
                metrics.put("processCpuLoad", sunOsBean.getProcessCpuLoad());
                metrics.put("systemCpuLoad", sunOsBean.getSystemCpuLoad());
            }
            
        } catch (Exception e) {
            log.error("获取服务器指标失败", e);
            metrics.put("error", "获取服务器指标失败: " + e.getMessage());
        }
        
        return metrics;
    }

    @Override
    public Map<String, Object> getJvmMemoryInfo() {
        Map<String, Object> memoryInfo = new HashMap<>();
        
        try {
            MemoryMXBean memoryBean = ManagementFactory.getMemoryMXBean();
            MemoryUsage heapUsage = memoryBean.getHeapMemoryUsage();
            MemoryUsage nonHeapUsage = memoryBean.getNonHeapMemoryUsage();
            
            // 堆内存信息
            Map<String, Object> heapInfo = new HashMap<>();
            heapInfo.put("init", heapUsage.getInit());
            heapInfo.put("used", heapUsage.getUsed());
            heapInfo.put("committed", heapUsage.getCommitted());
            heapInfo.put("max", heapUsage.getMax());
            heapInfo.put("usagePercentage", (double) heapUsage.getUsed() / heapUsage.getMax() * 100);
            
            // 非堆内存信息
            Map<String, Object> nonHeapInfo = new HashMap<>();
            nonHeapInfo.put("init", nonHeapUsage.getInit());
            nonHeapInfo.put("used", nonHeapUsage.getUsed());
            nonHeapInfo.put("committed", nonHeapUsage.getCommitted());
            nonHeapInfo.put("max", nonHeapUsage.getMax());
            
            memoryInfo.put("heap", heapInfo);
            memoryInfo.put("nonHeap", nonHeapInfo);
            
            // 内存池信息
            List<Map<String, Object>> memoryPools = new ArrayList<>();
            for (MemoryPoolMXBean poolBean : ManagementFactory.getMemoryPoolMXBeans()) {
                Map<String, Object> poolInfo = new HashMap<>();
                poolInfo.put("name", poolBean.getName());
                poolInfo.put("type", poolBean.getType().toString());
                
                MemoryUsage usage = poolBean.getUsage();
                if (usage != null) {
                    poolInfo.put("used", usage.getUsed());
                    poolInfo.put("committed", usage.getCommitted());
                    poolInfo.put("max", usage.getMax());
                }
                
                memoryPools.add(poolInfo);
            }
            memoryInfo.put("memoryPools", memoryPools);
            
        } catch (Exception e) {
            log.error("获取JVM内存信息失败", e);
            memoryInfo.put("error", "获取JVM内存信息失败: " + e.getMessage());
        }
        
        return memoryInfo;
    }

    @Override
    public Map<String, Object> getCpuUsageInfo() {
        Map<String, Object> cpuInfo = new HashMap<>();
        
        try {
            OperatingSystemMXBean osBean = ManagementFactory.getOperatingSystemMXBean();
            
            cpuInfo.put("availableProcessors", osBean.getAvailableProcessors());
            cpuInfo.put("systemLoadAverage", osBean.getSystemLoadAverage());
            
            if (osBean instanceof com.sun.management.OperatingSystemMXBean) {
                com.sun.management.OperatingSystemMXBean sunOsBean = 
                    (com.sun.management.OperatingSystemMXBean) osBean;
                
                cpuInfo.put("processCpuLoad", sunOsBean.getProcessCpuLoad() * 100);
                cpuInfo.put("systemCpuLoad", sunOsBean.getSystemCpuLoad() * 100);
                cpuInfo.put("processCpuTime", sunOsBean.getProcessCpuTime());
            }
            
        } catch (Exception e) {
            log.error("获取CPU使用信息失败", e);
            cpuInfo.put("error", "获取CPU使用信息失败: " + e.getMessage());
        }
        
        return cpuInfo;
    }

    @Override
    public Map<String, Object> getDiskUsageInfo() {
        Map<String, Object> diskInfo = new HashMap<>();
        
        try {
            File[] roots = File.listRoots();
            List<Map<String, Object>> diskList = new ArrayList<>();
            
            long totalSpace = 0;
            long freeSpace = 0;
            
            for (File root : roots) {
                Map<String, Object> disk = new HashMap<>();
                disk.put("path", root.getAbsolutePath());
                disk.put("totalSpace", root.getTotalSpace());
                disk.put("freeSpace", root.getFreeSpace());
                disk.put("usableSpace", root.getUsableSpace());
                disk.put("usedSpace", root.getTotalSpace() - root.getFreeSpace());
                
                if (root.getTotalSpace() > 0) {
                    disk.put("usagePercentage", 
                        (double) (root.getTotalSpace() - root.getFreeSpace()) / root.getTotalSpace() * 100);
                }
                
                diskList.add(disk);
                
                totalSpace += root.getTotalSpace();
                freeSpace += root.getFreeSpace();
            }
            
            diskInfo.put("disks", diskList);
            diskInfo.put("totalSpace", totalSpace);
            diskInfo.put("freeSpace", freeSpace);
            diskInfo.put("usedSpace", totalSpace - freeSpace);
            
            if (totalSpace > 0) {
                diskInfo.put("overallUsagePercentage", (double) (totalSpace - freeSpace) / totalSpace * 100);
            }
            
        } catch (Exception e) {
            log.error("获取磁盘使用信息失败", e);
            diskInfo.put("error", "获取磁盘使用信息失败: " + e.getMessage());
        }
        
        return diskInfo;
    }

    @Override
    public Map<String, Object> getNetworkInfo() {
        Map<String, Object> networkInfo = new HashMap<>();
        
        try {
            // 这里可以添加网络接口信息获取逻辑
            networkInfo.put("message", "网络信息获取功能待实现");
            
        } catch (Exception e) {
            log.error("获取网络信息失败", e);
            networkInfo.put("error", "获取网络信息失败: " + e.getMessage());
        }
        
        return networkInfo;
    }

    @Override
    public Map<String, Object> getDatabasePoolStatus() {
        Map<String, Object> poolStatus = new HashMap<>();
        
        try {
            // 这里需要根据实际使用的连接池类型来获取状态
            // 例如HikariCP、Druid等
            poolStatus.put("message", "数据库连接池状态获取功能待实现");
            
            // 测试数据库连接
            try (Connection connection = dataSource.getConnection()) {
                poolStatus.put("connectionTest", "SUCCESS");
                poolStatus.put("databaseName", connection.getCatalog());
            }
            
        } catch (Exception e) {
            log.error("获取数据库连接池状态失败", e);
            poolStatus.put("error", "获取数据库连接池状态失败: " + e.getMessage());
            poolStatus.put("connectionTest", "FAILED");
        }
        
        return poolStatus;
    }

    @Override
    public Map<String, Object> getCacheUsageInfo() {
        Map<String, Object> cacheInfo = new HashMap<>();
        
        try {
            // 这里可以添加缓存使用情况获取逻辑（Redis、本地缓存等）
            cacheInfo.put("message", "缓存使用信息获取功能待实现");
            
        } catch (Exception e) {
            log.error("获取缓存使用信息失败", e);
            cacheInfo.put("error", "获取缓存使用信息失败: " + e.getMessage());
        }
        
        return cacheInfo;
    }

    @Override
    public Map<String, Object> getOnlineUserStats() {
        Map<String, Object> userStats = new HashMap<>();
        try {
            // 这里需要根据实际的用户会话管理来获取在线用户数
            userStats.put("onlineUsers", 0);
            userStats.put("totalSessions", 0);
            userStats.put("activeUsers", 0);
            userStats.put("message", "在线用户统计功能待实现");
            
        } catch (Exception e) {
            log.error("获取在线用户统计失败", e);
            userStats.put("error", "获取在线用户统计失败: " + e.getMessage());
        }
        
        return userStats;
    }

    @Override
    public Map<String, Object> getSystemLoadInfo() {
        Map<String, Object> loadInfo = new HashMap<>();
        
        try {
            OperatingSystemMXBean osBean = ManagementFactory.getOperatingSystemMXBean();
            
            loadInfo.put("systemLoadAverage", osBean.getSystemLoadAverage());
            loadInfo.put("availableProcessors", osBean.getAvailableProcessors());
            
            // 计算负载百分比
            double loadAverage = osBean.getSystemLoadAverage();
            if (loadAverage >= 0) {
                loadInfo.put("loadPercentage", (loadAverage / osBean.getAvailableProcessors()) * 100);
            }
            
        } catch (Exception e) {
            log.error("获取系统负载信息失败", e);
            loadInfo.put("error", "获取系统负载信息失败: " + e.getMessage());
        }
        
        return loadInfo;
    }

    @Override
    public Map<String, Object> getThreadInfo() {
        Map<String, Object> threadInfo = new HashMap<>();
        
        try {
            ThreadMXBean threadBean = ManagementFactory.getThreadMXBean();
            
            threadInfo.put("threadCount", threadBean.getThreadCount());
            threadInfo.put("peakThreadCount", threadBean.getPeakThreadCount());
            threadInfo.put("daemonThreadCount", threadBean.getDaemonThreadCount());
            threadInfo.put("totalStartedThreadCount", threadBean.getTotalStartedThreadCount());
            
            // 获取死锁线程
            long[] deadlockedThreads = threadBean.findDeadlockedThreads();
            threadInfo.put("deadlockedThreadCount", deadlockedThreads != null ? deadlockedThreads.length : 0);
            
        } catch (Exception e) {
            log.error("获取线程信息失败", e);
            threadInfo.put("error", "获取线程信息失败: " + e.getMessage());
        }
        
        return threadInfo;
    }

    @Override
    public Map<String, Object> getGarbageCollectionInfo() {
        Map<String, Object> gcInfo = new HashMap<>();
        
        try {
            List<Map<String, Object>> gcList = new ArrayList<>();
            
            for (GarbageCollectorMXBean gcBean : ManagementFactory.getGarbageCollectorMXBeans()) {
                Map<String, Object> gc = new HashMap<>();
                gc.put("name", gcBean.getName());
                gc.put("collectionCount", gcBean.getCollectionCount());
                gc.put("collectionTime", gcBean.getCollectionTime());
                gc.put("memoryPoolNames", Arrays.asList(gcBean.getMemoryPoolNames()));
                
                gcList.add(gc);
            }
            
            gcInfo.put("garbageCollectors", gcList);
            
        } catch (Exception e) {
            log.error("获取垃圾回收信息失败", e);
            gcInfo.put("error", "获取垃圾回收信息失败: " + e.getMessage());
        }
        
        return gcInfo;
    }

    @Override
    public List<Map<String, Object>> getHistoricalMetrics(LocalDateTime startTime, LocalDateTime endTime, String metricType) {
        List<Map<String, Object>> metrics = historicalMetrics.getOrDefault(metricType, new ArrayList<>());
        
        // 过滤时间范围内的数据
        return metrics.stream()
            .filter(metric -> {
                LocalDateTime timestamp = (LocalDateTime) metric.get("timestamp");
                return timestamp != null && 
                       (startTime == null || timestamp.isAfter(startTime)) &&
                       (endTime == null || timestamp.isBefore(endTime));
            })
            .toList();
    }

    @Override
    public Map<String, Object> getHealthCheckResults() {
        Map<String, Object> healthCheck = new HashMap<>();
        
        try {
            List<Map<String, Object>> checks = new ArrayList<>();
            
            // 数据库健康检查
            Map<String, Object> dbCheck = new HashMap<>();
            dbCheck.put("name", "数据库连接");
            try (Connection connection = dataSource.getConnection()) {
                dbCheck.put("status", "UP");
                dbCheck.put("message", "数据库连接正常");
            } catch (Exception e) {
                dbCheck.put("status", "DOWN");
                dbCheck.put("message", "数据库连接失败: " + e.getMessage());
            }
            checks.add(dbCheck);
            
            // 内存健康检查
            Map<String, Object> memoryCheck = new HashMap<>();
            memoryCheck.put("name", "内存使用");
            double memoryUsage = getMemoryUsage();
            if (memoryUsage < 80) {
                memoryCheck.put("status", "UP");
                memoryCheck.put("message", "内存使用正常: " + String.format("%.2f%%", memoryUsage));
            } else {
                memoryCheck.put("status", "WARNING");
                memoryCheck.put("message", "内存使用偏高: " + String.format("%.2f%%", memoryUsage));
            }
            checks.add(memoryCheck);
            
            // 磁盘健康检查
            Map<String, Object> diskCheck = new HashMap<>();
            diskCheck.put("name", "磁盘空间");
            double diskUsage = getDiskUsage();
            if (diskUsage < 80) {
                diskCheck.put("status", "UP");
                diskCheck.put("message", "磁盘空间充足: " + String.format("%.2f%%", diskUsage));
            } else {
                diskCheck.put("status", "WARNING");
                diskCheck.put("message", "磁盘空间不足: " + String.format("%.2f%%", diskUsage));
            }
            checks.add(diskCheck);
            
            healthCheck.put("checks", checks);
            healthCheck.put("overallStatus", getOverallHealthStatus(checks));
            
        } catch (Exception e) {
            log.error("健康检查失败", e);
            healthCheck.put("error", "健康检查失败: " + e.getMessage());
        }
        
        return healthCheck;
    }

    @Override
    public Map<String, Object> getApplicationConfig() {
        Map<String, Object> config = new HashMap<>();
        
        try {
            // 获取系统属性
            Properties systemProps = System.getProperties();
            Map<String, String> systemProperties = new HashMap<>();
            for (String key : systemProps.stringPropertyNames()) {
                systemProperties.put(key, systemProps.getProperty(key));
            }
            
            config.put("systemProperties", systemProperties);
            config.put("javaVersion", System.getProperty("java.version"));
            config.put("javaVendor", System.getProperty("java.vendor"));
            config.put("javaHome", System.getProperty("java.home"));
            config.put("osName", System.getProperty("os.name"));
            config.put("osVersion", System.getProperty("os.version"));
            config.put("userDir", System.getProperty("user.dir"));
            
        } catch (Exception e) {
            log.error("获取应用配置失败", e);
            config.put("error", "获取应用配置失败: " + e.getMessage());
        }
        
        return config;
    }

    @Override
    public Map<String, Object> getSystemEnvironment() {
        Map<String, Object> environment = new HashMap<>();
        
        try {
            environment.put("environmentVariables", System.getenv());
            
        } catch (Exception e) {
            log.error("获取系统环境失败", e);
            environment.put("error", "获取系统环境失败: " + e.getMessage());
        }
        
        return environment;
    }

    @Override
    public Map<String, Object> getErrorLogStats(int hours) {
        Map<String, Object> stats = new HashMap<>();
        
        try {
            // 这里需要根据实际的日志系统来统计错误日志
            stats.put("message", "错误日志统计功能待实现");
            stats.put("hours", hours);
            
        } catch (Exception e) {
            log.error("获取错误日志统计失败", e);
            stats.put("error", "获取错误日志统计失败: " + e.getMessage());
        }
        
        return stats;
    }

    @Override
    public Map<String, Object> getApiCallStats(int hours) {
        Map<String, Object> stats = new HashMap<>();
        
        try {
            // 这里需要根据实际的API调用记录来统计
            stats.put("message", "API调用统计功能待实现");
            stats.put("hours", hours);
            
        } catch (Exception e) {
            log.error("获取API调用统计失败", e);
            stats.put("error", "获取API调用统计失败: " + e.getMessage());
        }
        
        return stats;
    }

    @Override
    public Map<String, Object> getSlowQueryStats(int hours) {
        Map<String, Object> stats = new HashMap<>();
        
        try {
            // 这里需要根据实际的数据库慢查询日志来统计
            stats.put("message", "慢查询统计功能待实现");
            stats.put("hours", hours);
            
        } catch (Exception e) {
            log.error("获取慢查询统计失败", e);
            stats.put("error", "获取慢查询统计失败: " + e.getMessage());
        }
        
        return stats;
    }

    @Override
    public Map<String, Object> getUserActivityStats(int days) {
        Map<String, Object> stats = new HashMap<>();
        
        try {
            // 这里需要根据实际的用户活动记录来统计
            stats.put("message", "用户活跃度统计功能待实现");
            stats.put("days", days);
            
        } catch (Exception e) {
            log.error("获取用户活跃度统计失败", e);
            stats.put("error", "获取用户活跃度统计失败: " + e.getMessage());
        }
        
        return stats;
    }

    @Override
    public List<Map<String, Object>> getSystemAlerts() {
        return new ArrayList<>(systemAlerts);
    }

    @Override
    public boolean createAlert(String alertType, String level, String message, String details) {
        try {
            Map<String, Object> alert = new HashMap<>();
            alert.put("id", System.currentTimeMillis());
            alert.put("alertType", alertType);
            alert.put("level", level);
            alert.put("message", message);
            alert.put("details", details);
            alert.put("createTime", LocalDateTime.now());
            alert.put("status", "ACTIVE");
            
            systemAlerts.add(alert);
            
            log.warn("系统告警: [{}] {} - {}", level, alertType, message);
            return true;
            
        } catch (Exception e) {
            log.error("创建系统告警失败", e);
            return false;
        }
    }

    @Override
    public boolean clearAlerts(List<Long> alertIds) {
        try {
            systemAlerts.removeIf(alert -> {
                Object idObj = alert.get("id");
                if (idObj instanceof Long) {
                    return alertIds.contains((Long) idObj);
                }
                return false;
            });
            return true;
        } catch (Exception e) {
            log.error("清除告警失败", e);
            return false;
        }
    }

    @Override
    public boolean setMonitorThreshold(String metricType, double warningThreshold, double criticalThreshold, Long currentUserId) {
        try {
            Map<String, Double> thresholds = new HashMap<>();
            thresholds.put("warning", warningThreshold);
            thresholds.put("critical", criticalThreshold);
            
            monitorThresholds.put(metricType, thresholds);
            

            
            return true;
        } catch (Exception e) {
            log.error("设置监控阈值失败", e);
            return false;
        }
    }

    @Override
    public Map<String, Object> getMonitorThresholds() {
        return new HashMap<>(monitorThresholds);
    }

    @Override
    public Map<String, Object> performSystemDiagnosis() {
        Map<String, Object> diagnosis = new HashMap<>();
        
        try {
            List<String> issues = new ArrayList<>();
            List<String> recommendations = new ArrayList<>();
            
            // 内存诊断
            double memoryUsage = getMemoryUsage();
            if (memoryUsage > 80) {
                issues.add("内存使用率过高: " + String.format("%.2f%%", memoryUsage));
                recommendations.add("建议增加JVM堆内存大小或优化内存使用");
            }
            
            // 磁盘诊断
            double diskUsage = getDiskUsage();
            if (diskUsage > 80) {
                issues.add("磁盘使用率过高: " + String.format("%.2f%%", diskUsage));
                recommendations.add("建议清理磁盘空间或扩容");
            }
            
            // CPU诊断
            double cpuUsage = getCpuUsage();
            if (cpuUsage > 80) {
                issues.add("CPU使用率过高: " + String.format("%.2f%%", cpuUsage));
                recommendations.add("建议优化应用性能或增加CPU资源");
            }
            
            diagnosis.put("issues", issues);
            diagnosis.put("recommendations", recommendations);
            diagnosis.put("overallHealth", issues.isEmpty() ? "GOOD" : "WARNING");
            diagnosis.put("diagnosisTime", LocalDateTime.now());
            
        } catch (Exception e) {
            log.error("系统诊断失败", e);
            diagnosis.put("error", "系统诊断失败: " + e.getMessage());
        }
        
        return diagnosis;
    }

    @Override
    public Map<String, Object> getResourceUsageTrend(int hours) {
        Map<String, Object> trend = new HashMap<>();
        
        try {
            // 这里需要根据历史数据计算趋势
            trend.put("message", "资源使用趋势分析功能待实现");
            trend.put("hours", hours);
            
        } catch (Exception e) {
            log.error("获取资源使用趋势失败", e);
            trend.put("error", "获取资源使用趋势失败: " + e.getMessage());
        }
        
        return trend;
    }

    @Override
    public Map<String, Object> getDatabasePerformanceMetrics() {
        Map<String, Object> metrics = new HashMap<>();
        
        try {
            // 这里需要根据实际数据库类型获取性能指标
            metrics.put("message", "数据库性能指标获取功能待实现");
            
        } catch (Exception e) {
            log.error("获取数据库性能指标失败", e);
            metrics.put("error", "获取数据库性能指标失败: " + e.getMessage());
        }
        
        return metrics;
    }

    @Override
    public Map<String, Object> getApplicationStartupInfo() {
        Map<String, Object> startupInfo = new HashMap<>();
        try {
            RuntimeMXBean runtimeBean = ManagementFactory.getRuntimeMXBean();
            
            startupInfo.put("startTime", new Date(runtimeBean.getStartTime()));
            startupInfo.put("uptime", runtimeBean.getUptime());
            startupInfo.put("vmName", runtimeBean.getVmName());
            startupInfo.put("vmVersion", runtimeBean.getVmVersion());
            startupInfo.put("vmVendor", runtimeBean.getVmVendor());
            startupInfo.put("inputArguments", runtimeBean.getInputArguments());
            
        } catch (Exception e) {
            log.error("获取应用启动信息失败", e);
            startupInfo.put("error", "获取应用启动信息失败: " + e.getMessage());
        }
        
        return startupInfo;
    }

    @Override
    public Map<String, Object> getSystemVersionInfo() {
        Map<String, Object> versionInfo = new HashMap<>();
        
        try {
            versionInfo.put("applicationVersion", "1.0.0");
            versionInfo.put("javaVersion", System.getProperty("java.version"));
            versionInfo.put("springBootVersion", "获取Spring Boot版本功能待实现");
            versionInfo.put("buildTime", "构建时间获取功能待实现");
            
        } catch (Exception e) {
            log.error("获取系统版本信息失败", e);
            versionInfo.put("error", "获取系统版本信息失败: " + e.getMessage());
        }
        
        return versionInfo;
    }

    @Override
    public Map<String, Object> getRealTimeMetrics() {
        Map<String, Object> metrics = new HashMap<>();
        
        try {
            metrics.put("timestamp", LocalDateTime.now());
            metrics.put("cpuUsage", getCpuUsage());
            metrics.put("memoryUsage", getMemoryUsage());
            metrics.put("diskUsage", getDiskUsage());
            metrics.put("threadCount", ManagementFactory.getThreadMXBean().getThreadCount());
            
            OperatingSystemMXBean osBean = ManagementFactory.getOperatingSystemMXBean();
            metrics.put("systemLoad", osBean.getSystemLoadAverage());
            
        } catch (Exception e) {
            log.error("获取实时监控数据失败", e);
            metrics.put("error", "获取实时监控数据失败: " + e.getMessage());
        }
        
        return metrics;
    }

    @Override
    public Map<String, Object> exportMonitorReport(LocalDateTime startTime, LocalDateTime endTime, String reportType) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            // 这里需要实现监控报告导出功能
            result.put("message", "监控报告导出功能待实现");
            result.put("startTime", startTime);
            result.put("endTime", endTime);
            result.put("reportType", reportType);
            
        } catch (Exception e) {
            log.error("导出监控报告失败", e);
            result.put("error", "导出监控报告失败: " + e.getMessage());
        }
        
        return result;
    }

    @Override
    public Map<String, Object> getCapacityPlanningAdvice() {
        Map<String, Object> advice = new HashMap<>();
        
        try {
            List<String> recommendations = new ArrayList<>();
            
            // 基于当前资源使用情况给出建议
            double memoryUsage = getMemoryUsage();
            if (memoryUsage > 70) {
                recommendations.add("内存使用率较高，建议考虑增加内存容量");
            }
            
            double diskUsage = getDiskUsage();
            if (diskUsage > 70) {
                recommendations.add("磁盘使用率较高，建议考虑扩容或清理");
            }
            
            double cpuUsage = getCpuUsage();
            if (cpuUsage > 70) {
                recommendations.add("CPU使用率较高，建议考虑增加CPU资源");
            }
            
            advice.put("recommendations", recommendations);
            advice.put("currentResourceUsage", Map.of(
                "memory", memoryUsage,
                "disk", diskUsage,
                "cpu", cpuUsage
            ));
            
        } catch (Exception e) {
            log.error("获取容量规划建议失败", e);
            advice.put("error", "获取容量规划建议失败: " + e.getMessage());
        }
        
        return advice;
    }

    @Override
    public List<Map<String, Object>> getPerformanceOptimizationAdvice() {
        List<Map<String, Object>> adviceList = new ArrayList<>();
        
        try {
            // JVM优化建议
            Map<String, Object> jvmAdvice = new HashMap<>();
            jvmAdvice.put("category", "JVM优化");
            jvmAdvice.put("advice", "根据应用特点调整JVM参数，如堆大小、GC策略等");
            jvmAdvice.put("priority", "HIGH");
            adviceList.add(jvmAdvice);
            
            // 数据库优化建议
            Map<String, Object> dbAdvice = new HashMap<>();
            dbAdvice.put("category", "数据库优化");
            dbAdvice.put("advice", "优化SQL查询，添加适当索引，调整连接池配置");
            dbAdvice.put("priority", "MEDIUM");
            adviceList.add(dbAdvice);
            
            // 缓存优化建议
            Map<String, Object> cacheAdvice = new HashMap<>();
            cacheAdvice.put("category", "缓存优化");
            cacheAdvice.put("advice", "合理使用缓存，减少数据库访问压力");
            cacheAdvice.put("priority", "MEDIUM");
            adviceList.add(cacheAdvice);
            
        } catch (Exception e) {
            log.error("获取性能优化建议失败", e);
        }
        
        return adviceList;
    }

    @Override
    public boolean recordMetric(String metricType, double value, LocalDateTime timestamp) {
        try {
            Map<String, Object> metric = new HashMap<>();
            metric.put("value", value);
            metric.put("timestamp", timestamp != null ? timestamp : LocalDateTime.now());
            
            historicalMetrics.computeIfAbsent(metricType, k -> new ArrayList<>()).add(metric);
            
            // 限制历史数据数量，避免内存溢出
            List<Map<String, Object>> metrics = historicalMetrics.get(metricType);
            if (metrics.size() > 1000) {
                metrics.remove(0);
            }
            
            return true;
        } catch (Exception e) {
            log.error("记录性能指标失败", e);
            return false;
        }
    }

    @Override
    public Map<String, Object> cleanHistoricalData(int retentionDays) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            LocalDateTime cutoffTime = LocalDateTime.now().minusDays(retentionDays);
            int totalCleaned = 0;
            
            for (String metricType : historicalMetrics.keySet()) {
                List<Map<String, Object>> metrics = historicalMetrics.get(metricType);
                int originalSize = metrics.size();
                
                metrics.removeIf(metric -> {
                    LocalDateTime timestamp = (LocalDateTime) metric.get("timestamp");
                    return timestamp != null && timestamp.isBefore(cutoffTime);
                });
                
                totalCleaned += (originalSize - metrics.size());
            }
            
            result.put("success", true);
            result.put("cleanedCount", totalCleaned);
            result.put("retentionDays", retentionDays);
            result.put("message", "清理完成");
            
        } catch (Exception e) {
            log.error("清理历史监控数据失败", e);
            result.put("success", false);
            result.put("message", "清理失败: " + e.getMessage());
        }
        
        return result;
    }

    // 辅助方法
    private long getSystemUptime() {
        return ManagementFactory.getRuntimeMXBean().getUptime();
    }

    private double getCpuUsage() {
        try {
            OperatingSystemMXBean osBean = ManagementFactory.getOperatingSystemMXBean();
            if (osBean instanceof com.sun.management.OperatingSystemMXBean) {
                return ((com.sun.management.OperatingSystemMXBean) osBean).getProcessCpuLoad() * 100;
            }
        } catch (Exception e) {
            log.debug("获取CPU使用率失败", e);
        }
        return 0.0;
    }

    private double getMemoryUsage() {
        try {
            MemoryMXBean memoryBean = ManagementFactory.getMemoryMXBean();
            MemoryUsage heapUsage = memoryBean.getHeapMemoryUsage();
            return (double) heapUsage.getUsed() / heapUsage.getMax() * 100;
        } catch (Exception e) {
            log.debug("获取内存使用率失败", e);
        }
        return 0.0;
    }

    private double getDiskUsage() {
        try {
            File[] roots = File.listRoots();
            long totalSpace = 0;
            long freeSpace = 0;
            
            for (File root : roots) {
                totalSpace += root.getTotalSpace();
                freeSpace += root.getFreeSpace();
            }
            
            if (totalSpace > 0) {
                return (double) (totalSpace - freeSpace) / totalSpace * 100;
            }
        } catch (Exception e) {
            log.debug("获取磁盘使用率失败", e);
        }
        return 0.0;
    }

    private int getOnlineUserCount() {
        // 这里需要根据实际的用户会话管理来获取
        return 0;
    }

    private String getSystemHealthStatus() {
        try {
            double memoryUsage = getMemoryUsage();
            double diskUsage = getDiskUsage();
            double cpuUsage = getCpuUsage();
            
            if (memoryUsage > 90 || diskUsage > 90 || cpuUsage > 90) {
                return "CRITICAL";
            } else if (memoryUsage > 80 || diskUsage > 80 || cpuUsage > 80) {
                return "WARNING";
            } else {
                return "HEALTHY";
            }
        } catch (Exception e) {
            return "UNKNOWN";
        }
    }

    private String getOverallHealthStatus(List<Map<String, Object>> checks) {
        boolean hasDown = checks.stream().anyMatch(check -> "DOWN".equals(check.get("status")));
        boolean hasWarning = checks.stream().anyMatch(check -> "WARNING".equals(check.get("status")));
        
        if (hasDown) {
            return "DOWN";
        } else if (hasWarning) {
            return "WARNING";
        } else {
            return "UP";
        }
    }
}