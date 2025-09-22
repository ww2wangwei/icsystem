package com.indochina.platform.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.indochina.platform.entity.PermissionConfig;
import com.indochina.platform.enums.UserType;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 权限配置表Mapper接口
 */
@Mapper
public interface PermissionConfigMapper extends BaseMapper<PermissionConfig> {

    /**
     * 根据用户类型获取权限配置
     * @param userType 用户类型
     * @return 权限配置列表
     */
    List<PermissionConfig> selectByUserType(@Param("userType") UserType userType);

    /**
     * 根据用户类型和资源类型获取权限配置
     * @param userType 用户类型
     * @param resourceType 资源类型
     * @return 权限配置
     */
    PermissionConfig selectByUserTypeAndResource(@Param("userType") UserType userType, 
                                                 @Param("resourceType") String resourceType);
}