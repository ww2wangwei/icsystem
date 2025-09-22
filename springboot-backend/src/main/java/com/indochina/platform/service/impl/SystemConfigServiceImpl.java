package com.indochina.platform.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.indochina.platform.entity.SystemConfig;
import com.indochina.platform.mapper.SystemConfigMapper;
import com.indochina.platform.service.SystemConfigService;
import com.indochina.platform.service.impl.BaseServiceImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 系统配置业务逻辑实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SystemConfigServiceImpl extends BaseServiceImpl<SystemConfigMapper, SystemConfig> implements SystemConfigService {

    @Override
    public IPage<SystemConfig> getConfigPage(Page<SystemConfig> page, String configKey, 
                                            String configName, String configType, Integer status) {
        
        LambdaQueryWrapper<SystemConfig> wrapper = new LambdaQueryWrapper<>();
        
        // 基本条件查询
        wrapper.like(StringUtils.hasText(configKey), SystemConfig::getConfigKey, configKey)
               .like(StringUtils.hasText(configName), SystemConfig::getConfigName, configName)
               .eq(StringUtils.hasText(configType), SystemConfig::getConfigType, configType)
               .eq(status != null, SystemConfig::getStatus, status);
        
        // 排序
        wrapper.orderByAsc(SystemConfig::getConfigType)
               .orderByAsc(SystemConfig::getSort)
               .orderByDesc(SystemConfig::getCreateTime);
        
        return this.page(page, wrapper);
    }

    @Override
    @Cacheable(value = "systemConfig", key = "#configKey")
    public String getConfigValue(String configKey) {
        SystemConfig config = baseMapper.selectByConfigKey(configKey);
        return config != null ? config.getConfigValue() : null;
    }

    @Override
    @Cacheable(value = "systemConfig", key = "#configKey + '_' + #defaultValue")
    public String getConfigValue(String configKey, String defaultValue) {
        String value = getConfigValue(configKey);
        return value != null ? value : defaultValue;
    }

    @Override
    public SystemConfig getByConfigKey(String configKey) {
        return baseMapper.selectByConfigKey(configKey);
    }

    @Override
    public List<SystemConfig> getByConfigType(String configType) {
        return baseMapper.selectByConfigType(configType);
    }

    @Override
    public List<SystemConfig> getEnabledConfigs() {
        return baseMapper.selectEnabledConfigs();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @CacheEvict(value = "systemConfig", allEntries = true)
    public boolean createConfig(SystemConfig config, Long currentUserId) {
        try {
            // 检查配置键是否已存在
            if (existsByConfigKey(config.getConfigKey(), null)) {
                log.warn("配置键已存在: {}", config.getConfigKey());
                return false;
            }
            
            // 设置默认值
            if (config.getStatus() == null) {
                config.setStatus(1); // 默认启用
            }
            if (config.getIsSystem() == null) {
                config.setIsSystem(0); // 默认非系统内置
            }
            if (config.getSort() == null) {
                config.setSort(0);
            }
            
            config.setCreateBy(currentUserId);
            config.setUpdateBy(currentUserId);
            config.setCreateTime(LocalDateTime.now());
            config.setUpdateTime(LocalDateTime.now());
            
            boolean result = this.save(config);
            
            if (result) {
                log.info("创建系统配置成功，配置键: {}, 操作用户: {}", config.getConfigKey(), currentUserId);
            }
            
            return result;
            
        } catch (Exception e) {
            log.error("创建系统配置失败，配置键: {}, 操作用户: {}", config.getConfigKey(), currentUserId, e);
            throw e;
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @CacheEvict(value = "systemConfig", allEntries = true)
    public boolean updateConfig(SystemConfig config, Long currentUserId) {
        try {
            // 检查配置是否存在
            SystemConfig existingConfig = this.getById(config.getId());
            if (existingConfig == null) {
                log.warn("配置不存在，ID: {}", config.getId());
                return false;
            }
            
            // 检查配置键是否重复
            if (existsByConfigKey(config.getConfigKey(), config.getId())) {
                log.warn("配置键已存在: {}", config.getConfigKey());
                return false;
            }
            
            // 系统内置配置不允许修改配置键和类型
            if (existingConfig.getIsSystem() != null && existingConfig.getIsSystem() == 1) {
                config.setConfigKey(existingConfig.getConfigKey());
                config.setConfigType(existingConfig.getConfigType());
                config.setIsSystem(existingConfig.getIsSystem());
            }
            
            config.setUpdateBy(currentUserId);
            config.setUpdateTime(LocalDateTime.now());
            
            boolean result = this.updateById(config);
            
            if (result) {
                log.info("更新系统配置成功，配置键: {}, 操作用户: {}", config.getConfigKey(), currentUserId);
            }
            
            return result;
            
        } catch (Exception e) {
            log.error("更新系统配置失败，配置ID: {}, 操作用户: {}", config.getId(), currentUserId, e);
            throw e;
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @CacheEvict(value = "systemConfig", allEntries = true)
    public boolean batchUpdateConfigs(List<SystemConfig> configs, Long currentUserId) {
        try {
            for (SystemConfig config : configs) {
                config.setUpdateBy(currentUserId);
                config.setUpdateTime(LocalDateTime.now());
            }
            
            int updateCount = baseMapper.batchUpdateConfigValue(configs);
            boolean result = updateCount == configs.size();
            
            if (result) {
                log.info("批量更新系统配置成功，更新数量: {}, 操作用户: {}", updateCount, currentUserId);
            }
            
            return result;
            
        } catch (Exception e) {
            log.error("批量更新系统配置失败，操作用户: {}", currentUserId, e);
            throw e;
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @CacheEvict(value = "systemConfig", allEntries = true)
    public boolean deleteConfig(Long id, Long currentUserId) {
        try {
            SystemConfig config = this.getById(id);
            if (config == null) {
                log.warn("配置不存在，ID: {}", id);
                return false;
            }
            
            // 系统内置配置不允许删除
            if (config.getIsSystem() != null && config.getIsSystem() == 1) {
                log.warn("系统内置配置不允许删除，配置键: {}", config.getConfigKey());
                return false;
            }
            
            boolean result = this.removeById(id);
            
            if (result) {
                log.info("删除系统配置成功，配置键: {}, 操作用户: {}", config.getConfigKey(), currentUserId);
            }
            
            return result;
            
        } catch (Exception e) {
            log.error("删除系统配置失败，配置ID: {}, 操作用户: {}", id, currentUserId, e);
            throw e;
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @CacheEvict(value = "systemConfig", allEntries = true)
    public boolean batchDeleteConfigs(List<Long> ids, Long currentUserId) {
        try {
            // 检查是否包含系统内置配置
            LambdaQueryWrapper<SystemConfig> wrapper = new LambdaQueryWrapper<>();
            wrapper.in(SystemConfig::getId, ids)
                   .eq(SystemConfig::getIsSystem, 1);
            
            long systemConfigCount = this.count(wrapper);
            if (systemConfigCount > 0) {
                log.warn("批量删除包含系统内置配置，不允许删除");
                return false;
            }
            
            boolean result = this.removeByIds(ids);
            
            if (result) {
                log.info("批量删除系统配置成功，删除数量: {}, 操作用户: {}", ids.size(), currentUserId);
            }
            
            return result;
            
        } catch (Exception e) {
            log.error("批量删除系统配置失败，操作用户: {}", currentUserId, e);
            throw e;
        }
    }

    @Override
    public boolean existsByConfigKey(String configKey, Long excludeId) {
        return baseMapper.countByConfigKey(configKey, excludeId) > 0;
    }

    @Override
    public List<Map<String, Object>> getConfigTypeStats() {
        return baseMapper.selectConfigTypeStats();
    }

    @Override
    @CacheEvict(value = "systemConfig", allEntries = true)
    public void refreshConfigCache() {
        log.info("刷新系统配置缓存");
    }

    @Override
    public List<SystemConfig> exportConfigs(String configType) {
        LambdaQueryWrapper<SystemConfig> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StringUtils.hasText(configType), SystemConfig::getConfigType, configType)
               .orderByAsc(SystemConfig::getConfigType)
               .orderByAsc(SystemConfig::getSort);
        
        return this.list(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @CacheEvict(value = "systemConfig", allEntries = true)
    public boolean importConfigs(List<SystemConfig> configs, Long currentUserId) {
        try {
            int successCount = 0;
            
            for (SystemConfig config : configs) {
                // 检查配置键是否已存在
                if (!existsByConfigKey(config.getConfigKey(), null)) {
                    config.setId(null); // 清空ID，让数据库自动生成
                    config.setCreateBy(currentUserId);
                    config.setUpdateBy(currentUserId);
                    config.setCreateTime(LocalDateTime.now());
                    config.setUpdateTime(LocalDateTime.now());
                    
                    if (this.save(config)) {
                        successCount++;
                    }
                } else {
                    log.warn("导入配置时发现重复配置键: {}", config.getConfigKey());
                }
            }
            
            log.info("导入系统配置完成，成功导入: {}/{}, 操作用户: {}", successCount, configs.size(), currentUserId);
            return successCount > 0;
            
        } catch (Exception e) {
            log.error("导入系统配置失败，操作用户: {}", currentUserId, e);
            throw e;
        }
    }
}