package com.indochina.platform.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.indochina.platform.entity.Student;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;
import java.util.Map;

/**
 * 留学生数据访问层
 */
@Mapper
public interface StudentMapper extends BaseMapper<Student> {
    
    /**
     * 根据用户ID查询留学生信息
     * @param userId 用户ID
     * @return 留学生信息
     */
    @Select("SELECT * FROM student WHERE user_id = #{userId} AND is_deleted = 0")
    Student selectByUserId(@Param("userId") Long userId);
    
    /**
     * 按简历状态统计
     * @param currentUserId 当前用户ID，如果为null则统计全部数据
     * @return 统计结果
     */
    @Select("<script>" +
            "SELECT status, COUNT(*) as count " +
            "FROM student " +
            "WHERE is_deleted = 0 " +
            "<if test='currentUserId != null'>" +
            "AND (user_id = #{currentUserId} OR create_by = #{currentUserId})" +
            "</if>" +
            "GROUP BY status" +
            "</script>")
    List<Map<String, Object>> selectStatusStats(@Param("currentUserId") Long currentUserId);
    
    /**
     * 按中文水平统计
     * @param currentUserId 当前用户ID，如果为null则统计全部数据
     * @return 统计结果
     */
    @Select("<script>" +
            "SELECT chinese_level, COUNT(*) as count " +
            "FROM student " +
            "WHERE is_deleted = 0 " +
            "<if test='currentUserId != null'>" +
            "AND (user_id = #{currentUserId} OR create_by = #{currentUserId})" +
            "</if>" +
            "GROUP BY chinese_level" +
            "</script>")
    List<Map<String, Object>> selectChineseLevelStats(@Param("currentUserId") Long currentUserId);
    
    /**
     * 按学历层次统计
     * @param currentUserId 当前用户ID，如果为null则统计全部数据
     * @return 统计结果
     */
    @Select("<script>" +
            "SELECT education_level, COUNT(*) as count " +
            "FROM student " +
            "WHERE is_deleted = 0 " +
            "<if test='currentUserId != null'>" +
            "AND (user_id = #{currentUserId} OR create_by = #{currentUserId})" +
            "</if>" +
            "GROUP BY education_level" +
            "</script>")
    List<Map<String, Object>> selectEducationLevelStats(@Param("currentUserId") Long currentUserId);
    
    /**
     * 按国籍统计
     * @param currentUserId 当前用户ID，如果为null则统计全部数据
     * @return 统计结果
     */
    @Select("<script>" +
            "SELECT nationality, COUNT(*) as count " +
            "FROM student " +
            "WHERE is_deleted = 0 " +
            "<if test='currentUserId != null'>" +
            "AND (user_id = #{currentUserId} OR create_by = #{currentUserId})" +
            "</if>" +
            "GROUP BY nationality " +
            "ORDER BY count DESC" +
            "</script>")
    List<Map<String, Object>> selectNationalityStats(@Param("currentUserId") Long currentUserId);
    
    /**
     * 批量审核简历
     * @param ids 学生ID列表
     * @param status 审核状态
     * @param reviewNotes 审核意见
     * @param reviewedBy 审核人
     * @return 更新行数
     */
    @Update("<script>" +
            "UPDATE student SET " +
            "status = #{status}, " +
            "review_notes = #{reviewNotes}, " +
            "reviewed_by = #{reviewedBy}, " +
            "reviewed_at = NOW(), " +
            "update_time = NOW(), " +
            "update_by = #{reviewedBy} " +
            "WHERE id IN " +
            "<foreach collection='ids' item='id' open='(' separator=',' close=')'>" +
            "#{id}" +
            "</foreach>" +
            "AND is_deleted = 0" +
            "</script>")
    int batchUpdateReviewStatus(@Param("ids") List<Long> ids, 
                               @Param("status") String status,
                               @Param("reviewNotes") String reviewNotes,
                               @Param("reviewedBy") Long reviewedBy);
    
    /**
     * 获取待审核简历数量
     * @return 待审核数量
     */
    @Select("SELECT COUNT(*) FROM student WHERE status = 'pending' AND is_deleted = 0")
    Long selectPendingCount();
    
    /**
     * 获取最近提交的简历
     * @param limit 限制数量
     * @return 最近提交的简历列表
     */
    @Select("SELECT id, name, school, major, status, create_time " +
            "FROM student " +
            "WHERE is_deleted = 0 " +
            "ORDER BY create_time DESC " +
            "LIMIT #{limit}")
    List<Student> selectRecentSubmissions(@Param("limit") Integer limit);
}