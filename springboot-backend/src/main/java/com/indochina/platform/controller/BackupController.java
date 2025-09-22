package com.indochina.platform.controller;

import com.indochina.platform.service.BackupService;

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
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 数据备份恢复控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/backup")
@Tag(name = "数据备份恢复管理", description = "数据备份恢复相关接口")
public class BackupController {

    @Autowired
    private BackupService backupService;



    /**
     * 创建数据备份
     */
    @PostMapping("/create")
    @PreAuthorize("hasAuthority('backup:create')")
    @Operation(summary = "创建数据备份", description = "创建新的数据库备份")
    public ResponseEntity<Map<String, Object>> createBackup(
            @Parameter(description = "备份名称") @RequestParam String backupName,
            @Parameter(description = "备份描述") @RequestParam(required = false) String description,
            Authentication authentication) {
        
        try {
            Long currentUserId = getCurrentUserId(authentication);
            Map<String, Object> result = backupService.createBackup(backupName, description, currentUserId);
            

            
            return ResponseEntity.ok(result);
            
        } catch (Exception e) {
            log.error("创建备份失败", e);
            return ResponseEntity.internalServerError().body(
                Map.of("success", false, "message", "创建备份失败: " + e.getMessage())
            );
        }
    }

    /**
     * 创建自动备份
     */
    @PostMapping("/auto-create")
    @PreAuthorize("hasAuthority('backup:create')")
    @Operation(summary = "创建自动备份", description = "创建系统自动备份")
    public ResponseEntity<Map<String, Object>> createAutoBackup(Authentication authentication) {
        
        try {
            Map<String, Object> result = backupService.createAutoBackup();
            
            Long currentUserId = getCurrentUserId(authentication);

            
            return ResponseEntity.ok(result);
            
        } catch (Exception e) {
            log.error("创建自动备份失败", e);
            return ResponseEntity.internalServerError().body(
                Map.of("success", false, "message", "创建自动备份失败: " + e.getMessage())
            );
        }
    }

    /**
     * 恢复数据备份
     */
    @PostMapping("/restore/{backupId}")
    @PreAuthorize("hasAuthority('backup:restore')")
    @Operation(summary = "恢复数据备份", description = "从指定备份恢复数据")
    public ResponseEntity<Map<String, Object>> restoreBackup(
            @Parameter(description = "备份ID") @PathVariable Long backupId,
            Authentication authentication) {
        
        try {
            Long currentUserId = getCurrentUserId(authentication);
            Map<String, Object> result = backupService.restoreBackup(backupId, currentUserId);
            

            
            return ResponseEntity.ok(result);
            
        } catch (Exception e) {
            log.error("恢复备份失败", e);
            return ResponseEntity.internalServerError().body(
                Map.of("success", false, "message", "恢复备份失败: " + e.getMessage())
            );
        }
    }

    /**
     * 从文件恢复备份
     */
    @PostMapping("/restore-from-file")
    @PreAuthorize("hasAuthority('backup:restore')")
    @Operation(summary = "从文件恢复备份", description = "从上传的备份文件恢复数据")
    public ResponseEntity<Map<String, Object>> restoreFromFile(
            @Parameter(description = "备份文件") @RequestParam("file") MultipartFile file,
            Authentication authentication) {
        
        try {
            if (file.isEmpty()) {
                return ResponseEntity.badRequest().body(
                    Map.of("success", false, "message", "请选择备份文件")
                );
            }
            
            // 保存上传的文件到临时目录
            String tempFilePath = "/tmp/" + file.getOriginalFilename();
            file.transferTo(new java.io.File(tempFilePath));
            
            Long currentUserId = getCurrentUserId(authentication);
            Map<String, Object> result = backupService.restoreFromFile(tempFilePath, currentUserId);
            

            
            return ResponseEntity.ok(result);
            
        } catch (Exception e) {
            log.error("从文件恢复备份失败", e);
            return ResponseEntity.internalServerError().body(
                Map.of("success", false, "message", "从文件恢复备份失败: " + e.getMessage())
            );
        }
    }

    /**
     * 获取备份列表
     */
    @GetMapping("/list")
    @PreAuthorize("hasAuthority('backup:view')")
    @Operation(summary = "获取备份列表", description = "获取数据备份列表")
    public ResponseEntity<List<Map<String, Object>>> getBackupList(
            @Parameter(description = "开始时间") @RequestParam(required = false) 
            @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
            @Parameter(description = "结束时间") @RequestParam(required = false) 
            @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime,
            @Parameter(description = "备份类型") @RequestParam(required = false) String backupType) {
        
        try {
            List<Map<String, Object>> backupList = backupService.getBackupList(startTime, endTime, backupType);
            return ResponseEntity.ok(backupList);
            
        } catch (Exception e) {
            log.error("获取备份列表失败", e);
            return ResponseEntity.internalServerError().body(null);
        }
    }

    /**
     * 获取备份详情
     */
    @GetMapping("/detail/{backupId}")
    @PreAuthorize("hasAuthority('backup:view')")
    @Operation(summary = "获取备份详情", description = "获取指定备份的详细信息")
    public ResponseEntity<Map<String, Object>> getBackupDetail(
            @Parameter(description = "备份ID") @PathVariable Long backupId) {
        
        try {
            Map<String, Object> detail = backupService.getBackupDetail(backupId);
            return ResponseEntity.ok(detail);
            
        } catch (Exception e) {
            log.error("获取备份详情失败", e);
            return ResponseEntity.internalServerError().body(
                Map.of("success", false, "message", "获取备份详情失败: " + e.getMessage())
            );
        }
    }

    /**
     * 删除备份
     */
    @DeleteMapping("/delete/{backupId}")
    @PreAuthorize("hasAuthority('backup:delete')")
    @Operation(summary = "删除备份", description = "删除指定的数据备份")
    public ResponseEntity<Map<String, Object>> deleteBackup(
            @Parameter(description = "备份ID") @PathVariable Long backupId,
            Authentication authentication) {
        
        try {
            Long currentUserId = getCurrentUserId(authentication);
            boolean success = backupService.deleteBackup(backupId, currentUserId);
            

            
            return ResponseEntity.ok(Map.of(
                "success", success,
                "message", success ? "删除成功" : "删除失败"
            ));
            
        } catch (Exception e) {
            log.error("删除备份失败", e);
            return ResponseEntity.internalServerError().body(
                Map.of("success", false, "message", "删除备份失败: " + e.getMessage())
            );
        }
    }

    /**
     * 批量删除备份
     */
    @DeleteMapping("/batch-delete")
    @PreAuthorize("hasAuthority('backup:delete')")
    @Operation(summary = "批量删除备份", description = "批量删除多个数据备份")
    public ResponseEntity<Map<String, Object>> batchDeleteBackups(
            @Parameter(description = "备份ID列表") @RequestBody List<Long> backupIds,
            Authentication authentication) {
        
        try {
            Long currentUserId = getCurrentUserId(authentication);
            boolean success = backupService.batchDeleteBackups(backupIds, currentUserId);
            

            
            return ResponseEntity.ok(Map.of(
                "success", success,
                "message", success ? "批量删除成功" : "批量删除失败"
            ));
            
        } catch (Exception e) {
            log.error("批量删除备份失败", e);
            return ResponseEntity.internalServerError().body(
                Map.of("success", false, "message", "批量删除备份失败: " + e.getMessage())
            );
        }
    }

    /**
     * 验证备份文件
     */
    @PostMapping("/validate/{backupId}")
    @PreAuthorize("hasAuthority('backup:view')")
    @Operation(summary = "验证备份文件", description = "验证备份文件的完整性")
    public ResponseEntity<Map<String, Object>> validateBackup(
            @Parameter(description = "备份ID") @PathVariable Long backupId) {
        
        try {
            Map<String, Object> result = backupService.validateBackup(backupId);
            return ResponseEntity.ok(result);
            
        } catch (Exception e) {
            log.error("验证备份失败", e);
            return ResponseEntity.internalServerError().body(
                Map.of("success", false, "message", "验证备份失败: " + e.getMessage())
            );
        }
    }

    /**
     * 下载备份文件
     */
    @GetMapping("/download/{backupId}")
    @PreAuthorize("hasAuthority('backup:download')")
    @Operation(summary = "下载备份文件", description = "下载指定的备份文件")
    public ResponseEntity<Map<String, Object>> downloadBackup(
            @Parameter(description = "备份ID") @PathVariable Long backupId,
            Authentication authentication) {
        
        try {
            Map<String, Object> result = backupService.downloadBackup(backupId);
            
            Long currentUserId = getCurrentUserId(authentication);

            
            return ResponseEntity.ok(result);
            
        } catch (Exception e) {
            log.error("下载备份失败", e);
            return ResponseEntity.internalServerError().body(
                Map.of("success", false, "message", "下载备份失败: " + e.getMessage())
            );
        }
    }

    /**
     * 获取备份统计信息
     */
    @GetMapping("/statistics")
    @PreAuthorize("hasAuthority('backup:view')")
    @Operation(summary = "获取备份统计信息", description = "获取备份相关的统计数据")
    public ResponseEntity<Map<String, Object>> getBackupStatistics() {
        
        try {
            Map<String, Object> statistics = backupService.getBackupStatistics();
            return ResponseEntity.ok(statistics);
            
        } catch (Exception e) {
            log.error("获取备份统计失败", e);
            return ResponseEntity.internalServerError().body(
                Map.of("success", false, "message", "获取备份统计失败: " + e.getMessage())
            );
        }
    }

    /**
     * 清理过期备份
     */
    @PostMapping("/clean-expired")
    @PreAuthorize("hasAuthority('backup:manage')")
    @Operation(summary = "清理过期备份", description = "清理超过保留期限的备份文件")
    public ResponseEntity<Map<String, Object>> cleanExpiredBackups(
            @Parameter(description = "保留天数") @RequestParam(defaultValue = "30") int retentionDays,
            Authentication authentication) {
        
        try {
            Map<String, Object> result = backupService.cleanExpiredBackups(retentionDays);
            
            Long currentUserId = getCurrentUserId(authentication);

            
            return ResponseEntity.ok(result);
            
        } catch (Exception e) {
            log.error("清理过期备份失败", e);
            return ResponseEntity.internalServerError().body(
                Map.of("success", false, "message", "清理过期备份失败: " + e.getMessage())
            );
        }
    }

    /**
     * 设置自动备份配置
     */
    @PostMapping("/auto-config")
    @PreAuthorize("hasAuthority('backup:config')")
    @Operation(summary = "设置自动备份配置", description = "配置自动备份参数")
    public ResponseEntity<Map<String, Object>> setAutoBackupConfig(
            @Parameter(description = "是否启用") @RequestParam boolean enabled,
            @Parameter(description = "备份计划(cron表达式)") @RequestParam String schedule,
            @Parameter(description = "保留天数") @RequestParam int retentionDays,
            Authentication authentication) {
        
        try {
            Long currentUserId = getCurrentUserId(authentication);
            boolean success = backupService.setAutoBackupConfig(enabled, schedule, retentionDays, currentUserId);
            

            
            return ResponseEntity.ok(Map.of(
                "success", success,
                "message", success ? "配置成功" : "配置失败"
            ));
            
        } catch (Exception e) {
            log.error("设置自动备份配置失败", e);
            return ResponseEntity.internalServerError().body(
                Map.of("success", false, "message", "设置配置失败: " + e.getMessage())
            );
        }
    }

    /**
     * 获取自动备份配置
     */
    @GetMapping("/auto-config")
    @PreAuthorize("hasAuthority('backup:view')")
    @Operation(summary = "获取自动备份配置", description = "获取当前的自动备份配置")
    public ResponseEntity<Map<String, Object>> getAutoBackupConfig() {
        
        try {
            Map<String, Object> config = backupService.getAutoBackupConfig();
            return ResponseEntity.ok(config);
            
        } catch (Exception e) {
            log.error("获取自动备份配置失败", e);
            return ResponseEntity.internalServerError().body(
                Map.of("success", false, "message", "获取配置失败: " + e.getMessage())
            );
        }
    }

    /**
     * 测试数据库连接
     */
    @GetMapping("/test-connection")
    @PreAuthorize("hasAuthority('backup:view')")
    @Operation(summary = "测试数据库连接", description = "测试数据库连接状态")
    public ResponseEntity<Map<String, Object>> testDatabaseConnection() {
        
        try {
            Map<String, Object> result = backupService.testDatabaseConnection();
            return ResponseEntity.ok(result);
            
        } catch (Exception e) {
            log.error("测试数据库连接失败", e);
            return ResponseEntity.internalServerError().body(
                Map.of("success", false, "message", "测试连接失败: " + e.getMessage())
            );
        }
    }

    /**
     * 获取数据库信息
     */
    @GetMapping("/database-info")
    @PreAuthorize("hasAuthority('backup:view')")
    @Operation(summary = "获取数据库信息", description = "获取数据库基本信息")
    public ResponseEntity<Map<String, Object>> getDatabaseInfo() {
        
        try {
            Map<String, Object> info = backupService.getDatabaseInfo();
            return ResponseEntity.ok(info);
            
        } catch (Exception e) {
            log.error("获取数据库信息失败", e);
            return ResponseEntity.internalServerError().body(
                Map.of("success", false, "message", "获取数据库信息失败: " + e.getMessage())
            );
        }
    }

    /**
     * 导出表结构
     */
    @PostMapping("/export-structure")
    @PreAuthorize("hasAuthority('backup:export')")
    @Operation(summary = "导出表结构", description = "导出数据库表结构")
    public ResponseEntity<Map<String, Object>> exportTableStructure(
            @Parameter(description = "表名列表") @RequestBody(required = false) List<String> tableNames,
            Authentication authentication) {
        
        try {
            Map<String, Object> result = backupService.exportTableStructure(tableNames);
            
            Long currentUserId = getCurrentUserId(authentication);

            
            return ResponseEntity.ok(result);
            
        } catch (Exception e) {
            log.error("导出表结构失败", e);
            return ResponseEntity.internalServerError().body(
                Map.of("success", false, "message", "导出表结构失败: " + e.getMessage())
            );
        }
    }

    /**
     * 导出表数据
     */
    @PostMapping("/export-data")
    @PreAuthorize("hasAuthority('backup:export')")
    @Operation(summary = "导出表数据", description = "导出数据库表数据")
    public ResponseEntity<Map<String, Object>> exportTableData(
            @Parameter(description = "表名列表") @RequestBody List<String> tableNames,
            @Parameter(description = "查询条件") @RequestParam(required = false) Map<String, String> whereConditions,
            Authentication authentication) {
        
        try {
            Map<String, Object> result = backupService.exportTableData(tableNames, whereConditions);
            
            Long currentUserId = getCurrentUserId(authentication);

            
            return ResponseEntity.ok(result);
            
        } catch (Exception e) {
            log.error("导出表数据失败", e);
            return ResponseEntity.internalServerError().body(
                Map.of("success", false, "message", "导出表数据失败: " + e.getMessage())
            );
        }
    }

    /**
     * 获取备份进度
     */
    @GetMapping("/progress/{taskId}")
    @PreAuthorize("hasAuthority('backup:view')")
    @Operation(summary = "获取备份进度", description = "获取备份任务的执行进度")
    public ResponseEntity<Map<String, Object>> getBackupProgress(
            @Parameter(description = "任务ID") @PathVariable String taskId) {
        
        try {
            Map<String, Object> progress = backupService.getBackupProgress(taskId);
            return ResponseEntity.ok(progress);
            
        } catch (Exception e) {
            log.error("获取备份进度失败", e);
            return ResponseEntity.internalServerError().body(
                Map.of("success", false, "message", "获取进度失败: " + e.getMessage())
            );
        }
    }

    /**
     * 取消备份任务
     */
    @PostMapping("/cancel/{taskId}")
    @PreAuthorize("hasAuthority('backup:manage')")
    @Operation(summary = "取消备份任务", description = "取消正在执行的备份任务")
    public ResponseEntity<Map<String, Object>> cancelBackupTask(
            @Parameter(description = "任务ID") @PathVariable String taskId,
            Authentication authentication) {
        
        try {
            boolean success = backupService.cancelBackupTask(taskId);
            
            Long currentUserId = getCurrentUserId(authentication);

            
            return ResponseEntity.ok(Map.of(
                "success", success,
                "message", success ? "任务已取消" : "取消失败"
            ));
            
        } catch (Exception e) {
            log.error("取消备份任务失败", e);
            return ResponseEntity.internalServerError().body(
                Map.of("success", false, "message", "取消任务失败: " + e.getMessage())
            );
        }
    }

    /**
     * 获取当前用户ID
     */
    private Long getCurrentUserId(Authentication authentication) {
        if (authentication != null && authentication.getPrincipal() instanceof Map) {
            @SuppressWarnings("unchecked")
            Map<String, Object> principal = (Map<String, Object>) authentication.getPrincipal();
            Object userId = principal.get("id");
            if (userId instanceof Number) {
                return ((Number) userId).longValue();
            }
        }
        return null;
    }
}