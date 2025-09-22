package com.indochina.platform.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.indochina.platform.entity.SystemConfig;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;
import java.util.Map;

/**
 * 系统配置数据访问层
 */
@Mapper
public interface SystemConfigMapper extends BaseMapper<SystemConfig> {
    
    /**
     * 根据配置键查询配置
     * @param configKey 配置键
     * @return 系统配置
     */
    @Select("SELECT * FROM sys_config WHERE config_key = #{configKey} AND is_deleted = 0")
    SystemConfig selectByConfigKey(@Param("configKey") String configKey);
    
    /**
     * 根据配置类型查询配置列表
     * @param configType 配置类型
     * @return 配置列表
     */
    @Select("SELECT * FROM sys_config WHERE config_type = #{configType} AND is_deleted = 0 ORDER BY sort ASC")
    List<SystemConfig> selectByConfigType(@Param("configType") String configType);
    
    /**
     * 查询所有启用的配置
     * @return 配置列表
     */
    @Select("SELECT * FROM sys_config WHERE status = 1 AND is_deleted = 0 ORDER BY config_type ASC, sort ASC")
    List<SystemConfig> selectEnabledConfigs();
    
    /**
     * 批量更新配置值
     * @param configs 配置列表
     * @return 更新数量
     */
    int batchUpdateConfigValue(@Param("configs") List<SystemConfig> configs);
    
    /**
     * 按配置类型统计
     * @return 统计结果
     */
    @Select("SELECT config_type, COUNT(*) as count FROM sys_config WHERE is_deleted = 0 GROUP BY config_type")
    List<Map<String, Object>> selectConfigTypeStats();
    
    /**
     * 检查配置键是否存在
     * @param configKey 配置键
     * @param excludeId 排除的ID（用于更新时检查）
     * @return 是否存在
     */
    @Select("<script>" +
            "SELECT COUNT(*) FROM sys_config WHERE is_deleted = 0 AND config_key = #{configKey}" +
            "<if test='excludeId != null'>" +
            " AND id != #{excludeId}" +
            "</if>" +
            "</script>")
    int countByConfigKey(@Param("configKey") String configKey, @Param("excludeId") Long excludeId);
}