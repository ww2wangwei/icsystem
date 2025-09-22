package com.indochina.platform.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 数据备份恢复服务接口
 */
public interface BackupService {

    /**
     * 创建数据库备份
     * @param backupName 备份名称
     * @param description 备份描述
     * @param currentUserId 当前用户ID
     * @return 备份结果信息
     */
    Map<String, Object> createBackup(String backupName, String description, Long currentUserId);

    /**
     * 创建自动备份
     * @return 备份结果信息
     */
    Map<String, Object> createAutoBackup();

    /**
     * 恢复数据库备份
     * @param backupId 备份ID
     * @param currentUserId 当前用户ID
     * @return 恢复结果信息
     */
    Map<String, Object> restoreBackup(Long backupId, Long currentUserId);

    /**
     * 从备份文件恢复
     * @param backupFilePath 备份文件路径
     * @param currentUserId 当前用户ID
     * @return 恢复结果信息
     */
    Map<String, Object> restoreFromFile(String backupFilePath, Long currentUserId);

    /**
     * 获取备份列表
     * @param startTime 开始时间（可选）
     * @param endTime 结束时间（可选）
     * @param backupType 备份类型（可选）
     * @return 备份列表
     */
    List<Map<String, Object>> getBackupList(LocalDateTime startTime, LocalDateTime endTime, String backupType);

    /**
     * 获取备份详情
     * @param backupId 备份ID
     * @return 备份详情
     */
    Map<String, Object> getBackupDetail(Long backupId);

    /**
     * 删除备份
     * @param backupId 备份ID
     * @param currentUserId 当前用户ID
     * @return 删除结果
     */
    boolean deleteBackup(Long backupId, Long currentUserId);

    /**
     * 批量删除备份
     * @param backupIds 备份ID列表
     * @param currentUserId 当前用户ID
     * @return 删除结果
     */
    boolean batchDeleteBackups(List<Long> backupIds, Long currentUserId);

    /**
     * 验证备份文件完整性
     * @param backupId 备份ID
     * @return 验证结果
     */
    Map<String, Object> validateBackup(Long backupId);

    /**
     * 下载备份文件
     * @param backupId 备份ID
     * @return 备份文件信息
     */
    Map<String, Object> downloadBackup(Long backupId);

    /**
     * 获取备份统计信息
     * @return 统计信息
     */
    Map<String, Object> getBackupStatistics();

    /**
     * 清理过期备份
     * @param retentionDays 保留天数
     * @return 清理结果
     */
    Map<String, Object> cleanExpiredBackups(int retentionDays);

    /**
     * 设置自动备份配置
     * @param enabled 是否启用
     * @param schedule 备份计划（cron表达式）
     * @param retentionDays 保留天数
     * @param currentUserId 当前用户ID
     * @return 设置结果
     */
    boolean setAutoBackupConfig(boolean enabled, String schedule, int retentionDays, Long currentUserId);

    /**
     * 获取自动备份配置
     * @return 配置信息
     */
    Map<String, Object> getAutoBackupConfig();

    /**
     * 测试数据库连接
     * @return 测试结果
     */
    Map<String, Object> testDatabaseConnection();

    /**
     * 获取数据库信息
     * @return 数据库信息
     */
    Map<String, Object> getDatabaseInfo();

    /**
     * 导出表结构
     * @param tableNames 表名列表（可选，为空则导出所有表）
     * @return 导出结果
     */
    Map<String, Object> exportTableStructure(List<String> tableNames);

    /**
     * 导出表数据
     * @param tableNames 表名列表
     * @param whereConditions 查询条件（可选）
     * @return 导出结果
     */
    Map<String, Object> exportTableData(List<String> tableNames, Map<String, String> whereConditions);

    /**
     * 获取备份进度
     * @param taskId 任务ID
     * @return 进度信息
     */
    Map<String, Object> getBackupProgress(String taskId);

    /**
     * 取消备份任务
     * @param taskId 任务ID
     * @return 取消结果
     */
    boolean cancelBackupTask(String taskId);
}