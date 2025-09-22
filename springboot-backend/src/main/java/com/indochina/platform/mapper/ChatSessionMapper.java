package com.indochina.platform.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.indochina.platform.entity.ChatSession;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 客服会话 Mapper
 */
@Mapper
public interface ChatSessionMapper extends BaseMapper<ChatSession> {
    
    /**
     * 根据会话ID查询会话信息
     */
    @Select("SELECT * FROM chat_sessions WHERE session_id = #{sessionId}")
    ChatSession findBySessionId(String sessionId);
    
    /**
     * 查询等待中的会话
     */
    @Select("SELECT * FROM chat_sessions WHERE status = 'waiting' ORDER BY created_at ASC")
    List<ChatSession> findWaitingSessions();
    
    /**
     * 查询指定客服的活跃会话
     */
    @Select("SELECT * FROM chat_sessions WHERE service_id = #{serviceId} AND status = 'connected'")
    List<ChatSession> findActiveSessionsByServiceId(Long serviceId);
}