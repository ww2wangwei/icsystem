package com.indochina.platform.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.indochina.platform.entity.AllianceMember;
import org.apache.ibatis.annotations.Mapper;

/**
 * 联盟成员数据访问层
 */
@Mapper
public interface AllianceMemberMapper extends BaseMapper<AllianceMember> {
    
}