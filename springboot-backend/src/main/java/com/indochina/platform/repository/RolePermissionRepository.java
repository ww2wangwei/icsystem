package com.indochina.platform.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.indochina.platform.entity.RolePermission;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 角色权限关联数据访问层
 */
@Mapper
public interface RolePermissionRepository extends BaseMapper<RolePermission> {

    /**
     * 根据角色ID查询角色权限关联列表
     * @param roleId 角色ID
     * @return 角色权限关联列表
     */
    @Select("SELECT * FROM sys_role_permission WHERE role_id = #{roleId}")
    List<RolePermission> findByRoleId(@Param("roleId") Long roleId);

    /**
     * 根据权限ID查询角色权限关联列表
     * @param permissionId 权限ID
     * @return 角色权限关联列表
     */
    @Select("SELECT * FROM sys_role_permission WHERE permission_id = #{permissionId}")
    List<RolePermission> findByPermissionId(@Param("permissionId") Long permissionId);

    /**
     * 根据角色ID和权限ID查询关联关系
     * @param roleId 角色ID
     * @param permissionId 权限ID
     * @return 角色权限关联对象
     */
    @Select("SELECT * FROM sys_role_permission WHERE role_id = #{roleId} AND permission_id = #{permissionId}")
    RolePermission findByRoleIdAndPermissionId(@Param("roleId") Long roleId, @Param("permissionId") Long permissionId);

    /**
     * 检查角色是否拥有指定权限
     * @param roleId 角色ID
     * @param permissionId 权限ID
     * @return 是否存在关联关系
     */
    @Select("SELECT COUNT(*) > 0 FROM sys_role_permission WHERE role_id = #{roleId} AND permission_id = #{permissionId}")
    boolean existsByRoleIdAndPermissionId(@Param("roleId") Long roleId, @Param("permissionId") Long permissionId);

    /**
     * 批量插入角色权限关联
     * @param roleId 角色ID
     * @param permissionIds 权限ID列表
     * @return 影响行数
     */
    @Insert("<script>" +
            "INSERT INTO sys_role_permission (role_id, permission_id, create_time, create_by) VALUES " +
            "<foreach collection='permissionIds' item='permissionId' separator=','>" +
            "(#{roleId}, #{permissionId}, NOW(), #{createBy})" +
            "</foreach>" +
            "</script>")
    int batchInsert(@Param("roleId") Long roleId, @Param("permissionIds") List<Long> permissionIds, @Param("createBy") Long createBy);

    /**
     * 根据角色ID删除所有权限关联
     * @param roleId 角色ID
     * @return 影响行数
     */
    @Delete("DELETE FROM sys_role_permission WHERE role_id = #{roleId}")
    int deleteByRoleId(@Param("roleId") Long roleId);

    /**
     * 根据权限ID删除所有角色关联
     * @param permissionId 权限ID
     * @return 影响行数
     */
    @Delete("DELETE FROM sys_role_permission WHERE permission_id = #{permissionId}")
    int deleteByPermissionId(@Param("permissionId") Long permissionId);

    /**
     * 删除指定角色的指定权限
     * @param roleId 角色ID
     * @param permissionId 权限ID
     * @return 影响行数
     */
    @Delete("DELETE FROM sys_role_permission WHERE role_id = #{roleId} AND permission_id = #{permissionId}")
    int deleteByRoleIdAndPermissionId(@Param("roleId") Long roleId, @Param("permissionId") Long permissionId);

    /**
     * 批量删除角色的指定权限
     * @param roleId 角色ID
     * @param permissionIds 权限ID列表
     * @return 影响行数
     */
    @Delete("<script>" +
            "DELETE FROM sys_role_permission WHERE role_id = #{roleId} AND permission_id IN " +
            "<foreach collection='permissionIds' item='permissionId' open='(' separator=',' close=')'>" +
            "#{permissionId}" +
            "</foreach>" +
            "</script>")
    int batchDeleteByRoleIdAndPermissionIds(@Param("roleId") Long roleId, @Param("permissionIds") List<Long> permissionIds);

    /**
     * 统计权限数量（按角色）
     * @param roleId 角色ID
     * @return 权限数量
     */
    @Select("SELECT COUNT(DISTINCT permission_id) FROM sys_role_permission WHERE role_id = #{roleId}")
    Long countPermissionsByRoleId(@Param("roleId") Long roleId);

    /**
     * 统计角色数量（按权限）
     * @param permissionId 权限ID
     * @return 角色数量
     */
    @Select("SELECT COUNT(DISTINCT role_id) FROM sys_role_permission WHERE permission_id = #{permissionId}")
    Long countRolesByPermissionId(@Param("permissionId") Long permissionId);

    /**
     * 查询拥有指定权限的角色ID列表
     * @param permissionId 权限ID
     * @return 角色ID列表
     */
    @Select("SELECT DISTINCT role_id FROM sys_role_permission WHERE permission_id = #{permissionId}")
    List<Long> findRoleIdsByPermissionId(@Param("permissionId") Long permissionId);

    /**
     * 查询角色拥有的权限ID列表
     * @param roleId 角色ID
     * @return 权限ID列表
     */
    @Select("SELECT DISTINCT permission_id FROM sys_role_permission WHERE role_id = #{roleId}")
    List<Long> findPermissionIdsByRoleId(@Param("roleId") Long roleId);

    /**
     * 根据多个角色ID查询权限ID列表
     * @param roleIds 角色ID列表
     * @return 权限ID列表
     */
    @Select("<script>" +
            "SELECT DISTINCT permission_id FROM sys_role_permission WHERE role_id IN " +
            "<foreach collection='roleIds' item='roleId' open='(' separator=',' close=')'>" +
            "#{roleId}" +
            "</foreach>" +
            "</script>")
    List<Long> findPermissionIdsByRoleIds(@Param("roleIds") List<Long> roleIds);
}