package com.indochina.platform.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.indochina.platform.entity.ChinaSchool;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

/**
 * 中国高校数据访问层
 */
@Mapper
public interface ChinaSchoolMapper extends BaseMapper<ChinaSchool> {
    
    /**
     * 按办学层次统计
     * @param currentUserId 当前用户ID，如果为null则统计全部数据
     * @return 统计结果
     */
    @Select("<script>" +
            "SELECT level, COUNT(*) as count " +
            "FROM china_school " +
            "WHERE is_deleted = 0 " +
            "<if test='currentUserId != null'>" +
            "AND (owner_user_id = #{currentUserId} OR create_by = #{currentUserId})" +
            "</if>" +
            "GROUP BY level" +
            "</script>")
    List<Map<String, Object>> selectLevelStats(@Param("currentUserId") Long currentUserId);
    
    /**
     * 按省份统计
     * @param currentUserId 当前用户ID，如果为null则统计全部数据
     * @return 统计结果
     */
    @Select("<script>" +
            "SELECT province, COUNT(*) as count " +
            "FROM china_school " +
            "WHERE is_deleted = 0 " +
            "<if test='currentUserId != null'>" +
            "AND (owner_user_id = #{currentUserId} OR create_by = #{currentUserId})" +
            "</if>" +
            "GROUP BY province" +
            "</script>")
    List<Map<String, Object>> selectProvinceStats(@Param("currentUserId") Long currentUserId);
}