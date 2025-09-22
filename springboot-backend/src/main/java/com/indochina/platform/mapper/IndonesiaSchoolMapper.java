package com.indochina.platform.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.indochina.platform.entity.IndonesiaSchool;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

/**
 * 印尼高校数据访问层
 */
@Mapper
public interface IndonesiaSchoolMapper extends BaseMapper<IndonesiaSchool> {
    
    /**
     * 按学校性质统计
     * @param currentUserId 当前用户ID，如果为null则统计全部数据
     * @return 统计结果
     */
    @Select("<script>" +
            "SELECT school_nature, COUNT(*) as count " +
            "FROM indonesia_school " +
            "WHERE is_deleted = 0 " +
            "<if test='currentUserId != null'>" +
            "AND (owner_user_id = #{currentUserId} OR create_by = #{currentUserId})" +
            "</if>" +
            "GROUP BY school_nature" +
            "</script>")
    List<Map<String, Object>> selectNatureStats(@Param("currentUserId") Long currentUserId);
    
    /**
     * 按地理位置统计
     * @param currentUserId 当前用户ID，如果为null则统计全部数据
     * @return 统计结果
     */
    @Select("<script>" +
            "SELECT location, COUNT(*) as count " +
            "FROM indonesia_school " +
            "WHERE is_deleted = 0 " +
            "<if test='currentUserId != null'>" +
            "AND (owner_user_id = #{currentUserId} OR create_by = #{currentUserId})" +
            "</if>" +
            "GROUP BY location" +
            "</script>")
    List<Map<String, Object>> selectLocationStats(@Param("currentUserId") Long currentUserId);
    
    /**
     * 按合作需求统计
     * @param currentUserId 当前用户ID，如果为null则统计全部数据
     * @return 统计结果
     */
    @Select("<script>" +
            "SELECT cooperation_needs, COUNT(*) as count " +
            "FROM indonesia_school " +
            "WHERE is_deleted = 0 " +
            "<if test='currentUserId != null'>" +
            "AND (owner_user_id = #{currentUserId} OR create_by = #{currentUserId})" +
            "</if>" +
            "GROUP BY cooperation_needs" +
            "</script>")
    List<Map<String, Object>> selectCooperationStats(@Param("currentUserId") Long currentUserId);
}