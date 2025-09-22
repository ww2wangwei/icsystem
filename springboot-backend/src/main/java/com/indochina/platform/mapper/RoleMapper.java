package com.indochina.platform.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.indochina.platform.entity.Role;
import org.apache.ibatis.annotations.Mapper;

/**
 * 角色Mapper接口
 */
@Mapper
public interface RoleMapper extends BaseMapper<Role> {
}