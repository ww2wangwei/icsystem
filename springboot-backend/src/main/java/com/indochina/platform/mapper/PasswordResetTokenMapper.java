package com.indochina.platform.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.indochina.platform.entity.PasswordResetToken;
import org.apache.ibatis.annotations.Mapper;

/**
 * 密码重置令牌Mapper接口
 */
@Mapper
public interface PasswordResetTokenMapper extends BaseMapper<PasswordResetToken> {
}