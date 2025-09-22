package com.indochina.platform.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.indochina.platform.entity.Role;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * 角色数据访问层
 */
@Mapper
public interface RoleRepository extends BaseMapper<Role> {

    /**
     * 根据角色编码查询角色
     * @param roleCode 角色编码
     * @return 角色对象
     */
    @Select("SELECT * FROM sys_role WHERE role_code = #{roleCode} AND is_deleted = 0")
    Role findByRoleCode(@Param("roleCode") String roleCode);

    /**
     * 根据角色名称查询角色
     * @param roleName 角色名称
     * @return 角色对象
     */
    @Select("SELECT * FROM sys_role WHERE role_name = #{roleName} AND is_deleted = 0")
    Role findByRoleName(@Param("roleName") String roleName);

    /**
     * 根据状态查询角色列表
     * @param status 状态
     * @return 角色列表
     */
    @Select("SELECT * FROM sys_role WHERE status = #{status} AND is_deleted = 0 ORDER BY sort_order ASC")
    List<Role> findByStatus(@Param("status") Integer status);

    /**
     * 查询所有启用的角色
     * @return 角色列表
     */
    @Select("SELECT * FROM sys_role WHERE status = 1 AND is_deleted = 0 ORDER BY sort_order ASC")
    List<Role> findAllEnabled();

    /**
     * 根据用户ID查询角色列表
     * @param userId 用户ID
     * @return 角色列表
     */
    @Select("SELECT r.* FROM sys_role r " +
            "INNER JOIN sys_user_role ur ON r.id = ur.role_id " +
            "WHERE ur.user_id = #{userId} AND r.is_deleted = 0 AND r.status = 1 " +
            "ORDER BY r.sort_order ASC")
    List<Role> findByUserId(@Param("userId") Long userId);

    /**
     * 根据权限ID查询拥有该权限的角色列表
     * @param permissionId 权限ID
     * @return 角色列表
     */
    @Select("SELECT r.* FROM sys_role r " +
            "INNER JOIN sys_role_permission rp ON r.id = rp.role_id " +
            "WHERE rp.permission_id = #{permissionId} AND r.is_deleted = 0 AND r.status = 1 " +
            "ORDER BY r.sort_order ASC")
    List<Role> findByPermissionId(@Param("permissionId") Long permissionId);

    /**
     * 统计角色数量
     * @param status 状态（可选）
     * @return 角色数量
     */
    @Select("<script>" +
            "SELECT COUNT(*) FROM sys_role WHERE is_deleted = 0 " +
            "<if test='status != null'>AND status = #{status}</if>" +
            "</script>")
    Long countByStatus(@Param("status") Integer status);

    /**
     * 更新角色状态
     * @param id 角色ID
     * @param status 新状态
     * @return 影响行数
     */
    @Update("UPDATE sys_role SET status = #{status}, update_time = NOW() WHERE id = #{id}")
    int updateStatus(@Param("id") Long id, @Param("status") Integer status);

    /**
     * 检查角色编码是否存在（排除指定ID）
     * @param roleCode 角色编码
     * @param excludeId 排除的角色ID
     * @return 是否存在
     */
    @Select("<script>" +
            "SELECT COUNT(*) FROM sys_role WHERE role_code = #{roleCode} AND is_deleted = 0 " +
            "<if test='excludeId != null'>AND id != #{excludeId}</if>" +
            "</script>")
    Long existsByRoleCode(@Param("roleCode") String roleCode, @Param("excludeId") Long excludeId);

    /**
     * 检查角色名称是否存在（排除指定ID）
     * @param roleName 角色名称
     * @param excludeId 排除的角色ID
     * @return 是否存在
     */
    @Select("<script>" +
            "SELECT COUNT(*) FROM sys_role WHERE role_name = #{roleName} AND is_deleted = 0 " +
            "<if test='excludeId != null'>AND id != #{excludeId}</if>" +
            "</script>")
    Long existsByRoleName(@Param("roleName") String roleName, @Param("excludeId") Long excludeId);
}