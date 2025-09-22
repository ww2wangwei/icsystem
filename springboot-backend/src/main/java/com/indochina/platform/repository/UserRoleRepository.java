package com.indochina.platform.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.indochina.platform.entity.UserRole;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 用户角色关联数据访问层
 */
@Mapper
public interface UserRoleRepository extends BaseMapper<UserRole> {

    /**
     * 根据用户ID查询用户角色关联列表
     * @param userId 用户ID
     * @return 用户角色关联列表
     */
    @Select("SELECT * FROM sys_user_role WHERE user_id = #{userId}")
    List<UserRole> findByUserId(@Param("userId") Long userId);

    /**
     * 根据角色ID查询用户角色关联列表
     * @param roleId 角色ID
     * @return 用户角色关联列表
     */
    @Select("SELECT * FROM sys_user_role WHERE role_id = #{roleId}")
    List<UserRole> findByRoleId(@Param("roleId") Long roleId);

    /**
     * 根据用户ID和角色ID查询关联关系
     * @param userId 用户ID
     * @param roleId 角色ID
     * @return 用户角色关联对象
     */
    @Select("SELECT * FROM sys_user_role WHERE user_id = #{userId} AND role_id = #{roleId}")
    UserRole findByUserIdAndRoleId(@Param("userId") Long userId, @Param("roleId") Long roleId);

    /**
     * 检查用户是否拥有指定角色
     * @param userId 用户ID
     * @param roleId 角色ID
     * @return 是否存在关联关系
     */
    @Select("SELECT COUNT(*) > 0 FROM sys_user_role WHERE user_id = #{userId} AND role_id = #{roleId}")
    boolean existsByUserIdAndRoleId(@Param("userId") Long userId, @Param("roleId") Long roleId);

    /**
     * 批量插入用户角色关联
     * @param userId 用户ID
     * @param roleIds 角色ID列表
     * @return 影响行数
     */
    @Insert("<script>" +
            "INSERT INTO sys_user_role (user_id, role_id, create_time, create_by) VALUES " +
            "<foreach collection='roleIds' item='roleId' separator=','>" +
            "(#{userId}, #{roleId}, NOW(), #{createBy})" +
            "</foreach>" +
            "</script>")
    int batchInsert(@Param("userId") Long userId, @Param("roleIds") List<Long> roleIds, @Param("createBy") Long createBy);

    /**
     * 根据用户ID删除所有角色关联
     * @param userId 用户ID
     * @return 影响行数
     */
    @Delete("DELETE FROM sys_user_role WHERE user_id = #{userId}")
    int deleteByUserId(@Param("userId") Long userId);

    /**
     * 根据角色ID删除所有用户关联
     * @param roleId 角色ID
     * @return 影响行数
     */
    @Delete("DELETE FROM sys_user_role WHERE role_id = #{roleId}")
    int deleteByRoleId(@Param("roleId") Long roleId);

    /**
     * 删除指定用户的指定角色
     * @param userId 用户ID
     * @param roleId 角色ID
     * @return 影响行数
     */
    @Delete("DELETE FROM sys_user_role WHERE user_id = #{userId} AND role_id = #{roleId}")
    int deleteByUserIdAndRoleId(@Param("userId") Long userId, @Param("roleId") Long roleId);

    /**
     * 批量删除用户的指定角色
     * @param userId 用户ID
     * @param roleIds 角色ID列表
     * @return 影响行数
     */
    @Delete("<script>" +
            "DELETE FROM sys_user_role WHERE user_id = #{userId} AND role_id IN " +
            "<foreach collection='roleIds' item='roleId' open='(' separator=',' close=')'>" +
            "#{roleId}" +
            "</foreach>" +
            "</script>")
    int batchDeleteByUserIdAndRoleIds(@Param("userId") Long userId, @Param("roleIds") List<Long> roleIds);

    /**
     * 统计用户数量（按角色）
     * @param roleId 角色ID
     * @return 用户数量
     */
    @Select("SELECT COUNT(DISTINCT user_id) FROM sys_user_role WHERE role_id = #{roleId}")
    Long countUsersByRoleId(@Param("roleId") Long roleId);

    /**
     * 统计角色数量（按用户）
     * @param userId 用户ID
     * @return 角色数量
     */
    @Select("SELECT COUNT(DISTINCT role_id) FROM sys_user_role WHERE user_id = #{userId}")
    Long countRolesByUserId(@Param("userId") Long userId);

    /**
     * 查询拥有指定角色的用户ID列表
     * @param roleId 角色ID
     * @return 用户ID列表
     */
    @Select("SELECT DISTINCT user_id FROM sys_user_role WHERE role_id = #{roleId}")
    List<Long> findUserIdsByRoleId(@Param("roleId") Long roleId);

    /**
     * 查询用户拥有的角色ID列表
     * @param userId 用户ID
     * @return 角色ID列表
     */
    @Select("SELECT DISTINCT role_id FROM sys_user_role WHERE user_id = #{userId}")
    List<Long> findRoleIdsByUserId(@Param("userId") Long userId);
}