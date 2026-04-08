package com.zekai.aidemo.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zekai.aidemo.entity.ChatHistory;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface ChatHistoryMapper extends BaseMapper<ChatHistory> {

    /**
     * 获取用户的最近对话记录
     */
    @Select("SELECT * FROM marine_chat_history WHERE user_id = #{userId} " +
            "ORDER BY created_at DESC LIMIT #{limit}")
    List<ChatHistory> getRecentChats(Integer userId, Integer limit);

    /**
     * 获取会话的所有对话
     */
    @Select("SELECT * FROM marine_chat_history WHERE session_id = #{sessionId} " +
            "ORDER BY created_at ASC")
    List<ChatHistory> getSessionChats(String sessionId);

    /**
     * 删除用户的旧对话记录（保留最近N条）
     */
    @Select("DELETE FROM marine_chat_history WHERE user_id = #{userId} " +
            "AND id NOT IN (SELECT id FROM (SELECT id FROM marine_chat_history " +
            "WHERE user_id = #{userId} ORDER BY created_at DESC LIMIT #{keepCount}) t)")
    void deleteOldChats(Integer userId, Integer keepCount);
}