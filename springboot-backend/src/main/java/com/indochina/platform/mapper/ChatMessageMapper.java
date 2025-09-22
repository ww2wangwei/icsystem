package com.indochina.platform.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.indochina.platform.entity.ChatMessage;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 聊天消息 Mapper
 */
@Mapper
public interface ChatMessageMapper extends BaseMapper<ChatMessage> {
    
    /**
     * 根据会话ID查询消息历史
     */
    @Select("SELECT * FROM chat_messages WHERE session_id = #{sessionId} ORDER BY created_at ASC LIMIT #{offset}, #{limit}")
    List<ChatMessage> findBySessionId(String sessionId, int offset, int limit);
    
    /**
     * 统计会话消息数量
     */
    @Select("SELECT COUNT(*) FROM chat_messages WHERE session_id = #{sessionId}")
    int countBySessionId(String sessionId);
    
    /**
     * 查询会话的最后一条消息
     */
    @Select("SELECT * FROM chat_messages WHERE session_id = #{sessionId} ORDER BY created_at DESC LIMIT 1")
    ChatMessage findLastMessageBySessionId(String sessionId);
}