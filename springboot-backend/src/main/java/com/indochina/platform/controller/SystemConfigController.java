package com.indochina.platform.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.indochina.platform.common.R;
import com.indochina.platform.entity.SystemConfig;
import com.indochina.platform.service.SystemConfigService;
import com.indochina.platform.security.UserPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 系统配置管理控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/system/config")
@RequiredArgsConstructor
@Validated
@Tag(name = "系统配置管理", description = "系统配置参数的增删改查等管理功能")
public class SystemConfigController {

    private final SystemConfigService systemConfigService;

    /**
     * 分页查询系统配置
     * @param current 当前页码
     * @param size 每页大小
     * @param configKey 配置键（可选）
     * @param configName 配置名称（可选）
     * @param configType 配置类型（可选）
     * @param status 状态（可选）
     * @return 分页结果
     */
    @GetMapping("/page")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN')")
    @Operation(summary = "分页查询系统配置", description = "支持按配置键、配置名称、配置类型等条件分页查询系统配置")
    public R<IPage<SystemConfig>> getConfigPage(
            @Parameter(description = "当前页码", example = "1") @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            @RequestParam(required = false) String configKey,
            @RequestParam(required = false) String configName,
            @RequestParam(required = false) String configType,
            @RequestParam(required = false) Integer status) {
        
        try {
            Page<SystemConfig> page = new Page<>(current, size);
            IPage<SystemConfig> result = systemConfigService.getConfigPage(page, configKey, configName, configType, status);
            return R.success(result);
            
        } catch (Exception e) {
            log.error("分页查询系统配置失败", e);
            return R.failed("查询系统配置失败: " + e.getMessage());
        }
    }

    /**
     * 根据配置键获取配置值
     * @param configKey 配置键
     * @return 配置值
     */
    @GetMapping("/value/{configKey}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN')")
    public R<String> getConfigValue(@PathVariable @NotBlank String configKey) {
        try {
            String value = systemConfigService.getConfigValue(configKey);
            return R.success(value);
            
        } catch (Exception e) {
            log.error("获取配置值失败，配置键: {}", configKey, e);
            return R.failed("获取配置值失败: " + e.getMessage());
        }
    }

    /**
     * 根据配置键获取配置对象
     * @param configKey 配置键
     * @return 配置对象
     */
    @GetMapping("/detail/{configKey}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN')")
    public R<SystemConfig> getConfigDetail(@PathVariable @NotBlank String configKey) {
        try {
            SystemConfig config = systemConfigService.getByConfigKey(configKey);
            if (config == null) {
                return R.failed("配置不存在");
            }
            return R.success(config);
            
        } catch (Exception e) {
            log.error("获取配置详情失败，配置键: {}", configKey, e);
            return R.failed("获取配置详情失败: " + e.getMessage());
        }
    }

    /**
     * 根据配置类型获取配置列表
     * @param configType 配置类型
     * @return 配置列表
     */
    @GetMapping("/type/{configType}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN')")
    public R<List<SystemConfig>> getConfigsByType(@PathVariable @NotBlank String configType) {
        try {
            List<SystemConfig> configs = systemConfigService.getByConfigType(configType);
            return R.success(configs);
            
        } catch (Exception e) {
            log.error("根据类型获取配置失败，配置类型: {}", configType, e);
            return R.failed("获取配置失败: " + e.getMessage());
        }
    }

    /**
     * 获取所有启用的配置
     * @return 启用的配置列表
     */
    @GetMapping("/enabled")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN')")
    public R<List<SystemConfig>> getEnabledConfigs() {
        try {
            List<SystemConfig> configs = systemConfigService.getEnabledConfigs();
            return R.success(configs);
            
        } catch (Exception e) {
            log.error("获取启用配置失败", e);
            return R.failed("获取启用配置失败: " + e.getMessage());
        }
    }

    /**
     * 获取公开的系统配置信息（用于前端页面显示）
     * @return 公开配置信息
     */
    @GetMapping("/public")
    public R<Map<String, String>> getPublicConfigs() {
        try {
            Map<String, String> publicConfigs = new HashMap<>();
            
            // 获取公开的配置项
            String systemName = systemConfigService.getConfigValue("system_name", "中印尼国际产教融合信息平台");
            String systemLogo = systemConfigService.getConfigValue("system_logo", "/images/logo.png");
            String siteDescription = systemConfigService.getConfigValue("site_description", "促进中印尼教育合作与人才交流的桥梁");
            String contactEmail = systemConfigService.getConfigValue("contact_email", "contact@example.com");
            String contactPhone = systemConfigService.getConfigValue("contact_phone", "+027 12345678");
            String contactAddress = systemConfigService.getConfigValue("contact_address", "湖北省武汉市洪山区花山街道花城大道软件新城2期b13栋");
            String systemCopyright = systemConfigService.getConfigValue("system_copyright", "© 2025 中印尼国际产教融合信息平台 版权所有");
            
            publicConfigs.put("systemName", systemName);
            publicConfigs.put("systemLogo", systemLogo);
            publicConfigs.put("siteDescription", siteDescription);
            publicConfigs.put("contactEmail", contactEmail);
            publicConfigs.put("contactPhone", contactPhone);
            publicConfigs.put("contactAddress", contactAddress);
            publicConfigs.put("systemCopyright", systemCopyright);
            
            return R.success(publicConfigs);
            
        } catch (Exception e) {
            log.error("获取公开配置失败", e);
            return R.failed("获取公开配置失败: " + e.getMessage());
        }
    }

    /**
     * 创建系统配置
     * @param config 配置信息
     * @return 创建结果
     */
    @PostMapping
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public R<String> createConfig(@RequestBody @Valid SystemConfig config) {
        try {
            Long currentUserId = getCurrentUserId();
            boolean success = systemConfigService.createConfig(config, currentUserId);
            
            if (success) {
                return R.success("创建系统配置成功");
            } else {
                return R.failed("创建系统配置失败，配置键可能已存在");
            }
            
        } catch (Exception e) {
            log.error("创建系统配置失败", e);
            return R.failed("创建系统配置失败: " + e.getMessage());
        }
    }

    /**
     * 更新系统配置
     * @param config 配置信息
     * @return 更新结果
     */
    @PutMapping
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public R<String> updateConfig(@RequestBody @Valid SystemConfig config) {
        try {
            if (config.getId() == null) {
                return R.failed("配置ID不能为空");
            }
            
            Long currentUserId = getCurrentUserId();
            boolean success = systemConfigService.updateConfig(config, currentUserId);
            
            if (success) {
                return R.success("更新系统配置成功");
            } else {
                return R.failed("更新系统配置失败，配置不存在或配置键重复");
            }
            
        } catch (Exception e) {
            log.error("更新系统配置失败", e);
            return R.failed("更新系统配置失败: " + e.getMessage());
        }
    }

    /**
     * 批量更新配置值
     * @param configs 配置列表
     * @return 更新结果
     */
    @PutMapping("/batch")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public R<String> batchUpdateConfigs(@RequestBody @NotEmpty List<SystemConfig> configs) {
        try {
            Long currentUserId = getCurrentUserId();
            boolean success = systemConfigService.batchUpdateConfigs(configs, currentUserId);
            
            if (success) {
                return R.success("批量更新系统配置成功");
            } else {
                return R.failed("批量更新系统配置失败");
            }
            
        } catch (Exception e) {
            log.error("批量更新系统配置失败", e);
            return R.failed("批量更新系统配置失败: " + e.getMessage());
        }
    }

    /**
     * 删除系统配置
     * @param id 配置ID
     * @return 删除结果
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public R<String> deleteConfig(@PathVariable @NotNull Long id) {
        try {
            Long currentUserId = getCurrentUserId();
            boolean success = systemConfigService.deleteConfig(id, currentUserId);
            
            if (success) {
                return R.success("删除系统配置成功");
            } else {
                return R.failed("删除系统配置失败，配置不存在或为系统内置配置");
            }
            
        } catch (Exception e) {
            log.error("删除系统配置失败，ID: {}", id, e);
            return R.failed("删除系统配置失败: " + e.getMessage());
        }
    }

    /**
     * 批量删除系统配置
     * @param ids 配置ID列表
     * @return 删除结果
     */
    @DeleteMapping("/batch")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public R<String> batchDeleteConfigs(@RequestBody @NotEmpty List<Long> ids) {
        try {
            Long currentUserId = getCurrentUserId();
            boolean success = systemConfigService.batchDeleteConfigs(ids, currentUserId);
            
            if (success) {
                return R.success("批量删除系统配置成功");
            } else {
                return R.failed("批量删除系统配置失败，可能包含系统内置配置");
            }
            
        } catch (Exception e) {
            log.error("批量删除系统配置失败", e);
            return R.failed("批量删除系统配置失败: " + e.getMessage());
        }
    }

    /**
     * 获取配置类型统计
     * @return 统计结果
     */
    @GetMapping("/stats/type")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN')")
    public R<List<Map<String, Object>>> getConfigTypeStats() {
        try {
            List<Map<String, Object>> stats = systemConfigService.getConfigTypeStats();
            return R.success(stats);
            
        } catch (Exception e) {
            log.error("获取配置类型统计失败", e);
            return R.failed("获取配置类型统计失败: " + e.getMessage());
        }
    }

    /**
     * 刷新配置缓存
     * @return 刷新结果
     */
    @PostMapping("/cache/refresh")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public R<String> refreshConfigCache() {
        try {
            systemConfigService.refreshConfigCache();
            return R.success("刷新配置缓存成功");
            
        } catch (Exception e) {
            log.error("刷新配置缓存失败", e);
            return R.failed("刷新配置缓存失败: " + e.getMessage());
        }
    }

    /**
     * 导出系统配置
     * @param configType 配置类型（可选）
     * @return 配置列表
     */
    @GetMapping("/export")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public R<List<SystemConfig>> exportConfigs(@RequestParam(required = false) String configType) {
        try {
            List<SystemConfig> configs = systemConfigService.exportConfigs(configType);
            return R.success(configs);
            
        } catch (Exception e) {
            log.error("导出系统配置失败", e);
            return R.failed("导出系统配置失败: " + e.getMessage());
        }
    }

    /**
     * 导入系统配置
     * @param configs 配置列表
     * @return 导入结果
     */
    @PostMapping("/import")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public R<String> importConfigs(@RequestBody @NotEmpty List<SystemConfig> configs) {
        try {
            Long currentUserId = getCurrentUserId();
            boolean success = systemConfigService.importConfigs(configs, currentUserId);
            
            if (success) {
                return R.success("导入系统配置成功");
            } else {
                return R.failed("导入系统配置失败");
            }
            
        } catch (Exception e) {
            log.error("导入系统配置失败", e);
            return R.failed("导入系统配置失败: " + e.getMessage());
        }
    }

    /**
     * 获取当前用户ID
     * @return 用户ID
     */
    private Long getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof UserPrincipal) {
            UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
            return userPrincipal.getId();
        }
        return null;
    }
}