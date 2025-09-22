package com.indochina.platform.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.indochina.platform.entity.SensitiveDataAccessLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 敏感信息访问日志Mapper接口
 * 
 * @author System
 * @since 2024-01-01
 */
@Mapper
public interface SensitiveDataAccessLogMapper extends BaseMapper<SensitiveDataAccessLog> {

    /**
     * 根据用户ID和时间范围查询访问日志
     * 
     * @param userId 用户ID
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 访问日志列表
     */
    @Select("SELECT * FROM sensitive_data_access_log WHERE user_id = #{userId} " +
            "AND create_time BETWEEN #{startTime} AND #{endTime} " +
            "ORDER BY create_time DESC")
    List<SensitiveDataAccessLog> selectByUserIdAndTimeRange(
            @Param("userId") Long userId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime
    );

    /**
     * 根据数据类型和数据ID查询访问日志
     * 
     * @param dataType 数据类型
     * @param dataId 数据ID
     * @return 访问日志列表
     */
    @Select("SELECT * FROM sensitive_data_access_log WHERE data_type = #{dataType} " +
            "AND data_id = #{dataId} ORDER BY create_time DESC")
    List<SensitiveDataAccessLog> selectByDataTypeAndId(
            @Param("dataType") String dataType,
            @Param("dataId") Long dataId
    );

    /**
     * 统计用户访问敏感信息的次数
     * 
     * @param userId 用户ID
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 访问次数统计
     */
    @Select("SELECT COUNT(*) as total_count, " +
            "COUNT(CASE WHEN access_result = 'success' THEN 1 END) as success_count, " +
            "COUNT(CASE WHEN access_result = 'denied' THEN 1 END) as denied_count " +
            "FROM sensitive_data_access_log WHERE user_id = #{userId} " +
            "AND create_time BETWEEN #{startTime} AND #{endTime}")
    Map<String, Object> countAccessByUserId(
            @Param("userId") Long userId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime
    );

    /**
     * 统计各数据类型的访问情况
     * 
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 数据类型访问统计
     */
    @Select("SELECT data_type, COUNT(*) as access_count " +
            "FROM sensitive_data_access_log " +
            "WHERE create_time BETWEEN #{startTime} AND #{endTime} " +
            "GROUP BY data_type ORDER BY access_count DESC")
    List<Map<String, Object>> countAccessByDataType(
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime
    );

    /**
     * 查询最近的访问日志
     * 
     * @param limit 限制数量
     * @return 最近访问日志列表
     */
    @Select("SELECT * FROM sensitive_data_access_log " +
            "ORDER BY create_time DESC LIMIT #{limit}")
    List<SensitiveDataAccessLog> selectRecentAccess(@Param("limit") int limit);
}