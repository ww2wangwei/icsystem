package com.indochina.platform.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.indochina.platform.entity.Permission;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 权限数据访问层
 */
@Mapper
public interface PermissionRepository extends BaseMapper<Permission> {

    /**
     * 根据权限编码查询权限
     * @param permissionCode 权限编码
     * @return 权限对象
     */
    @Select("SELECT * FROM sys_permission WHERE permission_code = #{permissionCode} AND is_deleted = 0")
    Permission findByPermissionCode(@Param("permissionCode") String permissionCode);

    /**
     * 根据父级ID查询子权限列表
     * @param parentId 父级权限ID
     * @return 权限列表
     */
    @Select("SELECT * FROM sys_permission WHERE parent_id = #{parentId} AND is_deleted = 0 ORDER BY sort_order ASC")
    List<Permission> findByParentId(@Param("parentId") Long parentId);

    /**
     * 根据权限类型查询权限列表
     * @param permissionType 权限类型
     * @return 权限列表
     */
    @Select("SELECT * FROM sys_permission WHERE permission_type = #{permissionType} AND is_deleted = 0 ORDER BY sort_order ASC")
    List<Permission> findByPermissionType(@Param("permissionType") Integer permissionType);

    /**
     * 根据状态查询权限列表
     * @param status 状态
     * @return 权限列表
     */
    @Select("SELECT * FROM sys_permission WHERE status = #{status} AND is_deleted = 0 ORDER BY sort_order ASC")
    List<Permission> findByStatus(@Param("status") Integer status);

    /**
     * 查询所有根权限（父级ID为0或null）
     * @return 根权限列表
     */
    @Select("SELECT * FROM sys_permission WHERE (parent_id = 0 OR parent_id IS NULL) AND is_deleted = 0 ORDER BY sort_order ASC")
    List<Permission> findRootPermissions();

    /**
     * 根据角色ID查询权限列表
     * @param roleId 角色ID
     * @return 权限列表
     */
    @Select("SELECT p.* FROM sys_permission p " +
            "INNER JOIN sys_role_permission rp ON p.id = rp.permission_id " +
            "WHERE rp.role_id = #{roleId} AND p.is_deleted = 0 AND p.status = 1 " +
            "ORDER BY p.sort_order ASC")
    List<Permission> findByRoleId(@Param("roleId") Long roleId);

    /**
     * 根据用户ID查询权限列表
     * @param userId 用户ID
     * @return 权限列表
     */
    @Select("SELECT DISTINCT p.* FROM sys_permission p " +
            "INNER JOIN sys_role_permission rp ON p.id = rp.permission_id " +
            "INNER JOIN sys_user_role ur ON rp.role_id = ur.role_id " +
            "WHERE ur.user_id = #{userId} AND p.is_deleted = 0 AND p.status = 1 " +
            "ORDER BY p.sort_order ASC")
    List<Permission> findByUserId(@Param("userId") Long userId);

    /**
     * 统计权限数量
     * @param status 状态（可选）
     * @return 权限数量
     */
    @Select("<script>" +
            "SELECT COUNT(*) FROM sys_permission WHERE is_deleted = 0 " +
            "<if test='status != null'>AND status = #{status}</if>" +
            "</script>")
    Long countByStatus(@Param("status") Integer status);
}