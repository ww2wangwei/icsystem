package com.indochina.platform.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.indochina.platform.entity.SystemConfig;

import java.util.List;
import java.util.Map;

/**
 * 系统配置业务逻辑接口
 */
public interface SystemConfigService extends BaseService<SystemConfig> {

    /**
     * 分页查询系统配置
     * 
     * @param page 分页参数
     * @param configKey 配置键（模糊查询）
     * @param configName 配置名称（模糊查询）
     * @param configType 配置类型
     * @param status 状态
     * @return 分页结果
     */
    IPage<SystemConfig> getConfigPage(Page<SystemConfig> page, String configKey, 
                                     String configName, String configType, Integer status);

    /**
     * 根据配置键获取配置值
     * 
     * @param configKey 配置键
     * @return 配置值
     */
    String getConfigValue(String configKey);

    /**
     * 根据配置键获取配置值，如果不存在则返回默认值
     * 
     * @param configKey 配置键
     * @param defaultValue 默认值
     * @return 配置值
     */
    String getConfigValue(String configKey, String defaultValue);

    /**
     * 根据配置键获取配置对象
     * 
     * @param configKey 配置键
     * @return 系统配置
     */
    SystemConfig getByConfigKey(String configKey);

    /**
     * 根据配置类型获取配置列表
     * 
     * @param configType 配置类型
     * @return 配置列表
     */
    List<SystemConfig> getByConfigType(String configType);

    /**
     * 获取所有启用的配置
     * 
     * @return 配置列表
     */
    List<SystemConfig> getEnabledConfigs();

    /**
     * 创建系统配置
     * 
     * @param config 配置信息
     * @param currentUserId 当前用户ID
     * @return 创建结果
     */
    boolean createConfig(SystemConfig config, Long currentUserId);

    /**
     * 更新系统配置
     * 
     * @param config 配置信息
     * @param currentUserId 当前用户ID
     * @return 更新结果
     */
    boolean updateConfig(SystemConfig config, Long currentUserId);

    /**
     * 批量更新配置值
     * 
     * @param configs 配置列表
     * @param currentUserId 当前用户ID
     * @return 更新结果
     */
    boolean batchUpdateConfigs(List<SystemConfig> configs, Long currentUserId);

    /**
     * 删除系统配置
     * 
     * @param id 配置ID
     * @param currentUserId 当前用户ID
     * @return 删除结果
     */
    boolean deleteConfig(Long id, Long currentUserId);

    /**
     * 批量删除系统配置
     * 
     * @param ids 配置ID列表
     * @param currentUserId 当前用户ID
     * @return 删除结果
     */
    boolean batchDeleteConfigs(List<Long> ids, Long currentUserId);

    /**
     * 检查配置键是否存在
     * 
     * @param configKey 配置键
     * @param excludeId 排除的ID（用于更新时检查）
     * @return 是否存在
     */
    boolean existsByConfigKey(String configKey, Long excludeId);

    /**
     * 获取配置类型统计
     * 
     * @return 统计结果
     */
    List<Map<String, Object>> getConfigTypeStats();

    /**
     * 刷新系统配置缓存
     */
    void refreshConfigCache();

    /**
     * 导出系统配置
     * 
     * @param configType 配置类型（可选）
     * @return 配置列表
     */
    List<SystemConfig> exportConfigs(String configType);

    /**
     * 导入系统配置
     * 
     * @param configs 配置列表
     * @param currentUserId 当前用户ID
     * @return 导入结果
     */
    boolean importConfigs(List<SystemConfig> configs, Long currentUserId);
}