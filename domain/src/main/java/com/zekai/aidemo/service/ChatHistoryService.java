package com.zekai.aidemo.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zekai.aidemo.entity.ChatHistory;
import com.zekai.aidemo.mapper.ChatHistoryMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class ChatHistoryService extends ServiceImpl<ChatHistoryMapper, ChatHistory> {
    
    /**
     * 保存用户消息
     */
    @Transactional
    public void saveMessage(Integer userId, String role, String content, Integer tokensUsed) {
        String sessionId = getOrCreateSessionId(userId);
        
        ChatHistory history = new ChatHistory();
        history.setUserId(userId);
        history.setSessionId(sessionId);
        history.setRole(role);
        history.setContent(content);
        history.setTokensUsed(tokensUsed != null ? tokensUsed : 0);
        
        save(history);
        
        // 保持每个用户最多50条记录，自动清理旧记录
        cleanOldMessages(userId);
    }
    
    /**
     * 保存消息（指定sessionId）
     */
    @Transactional
    public void saveMessageWithSession(Integer userId, String sessionId, String role, String content, Integer tokensUsed) {
        ChatHistory history = new ChatHistory();
        history.setUserId(userId);
        history.setSessionId(sessionId);
        history.setRole(role);
        history.setContent(content);
        history.setTokensUsed(tokensUsed != null ? tokensUsed : 0);
        
        save(history);
        
        // 保持每个用户最多50条记录
        cleanOldMessages(userId);
    }
    
    /**
     * 获取用户的所有消息（正序）
     */
    public List<ChatHistory> getAllMessages(Integer userId) {
        LambdaQueryWrapper<ChatHistory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ChatHistory::getUserId, userId)
               .orderByAsc(ChatHistory::getCreatedAt);
        return list(wrapper);
    }

    /**
     * 获取用户的消息总数
     */
    public long getMessageCount(Integer userId) {
        LambdaQueryWrapper<ChatHistory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ChatHistory::getUserId, userId);
        return count(wrapper);
    }

    /**
     * 删除指定 ID 及之前的消息（用于摘要后清理旧消息）
     */
    @Transactional
    public void deleteMessagesUpToId(Integer userId, Long maxId) {
        LambdaQueryWrapper<ChatHistory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ChatHistory::getUserId, userId)
               .le(ChatHistory::getId, maxId);
        remove(wrapper);
    }

    /**
     * 获取用户的最近对话记录（用于上下文）
     */
    public List<ChatHistory> getRecentMessages(Integer userId, int limit) {
        LambdaQueryWrapper<ChatHistory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ChatHistory::getUserId, userId)
               .orderByDesc(ChatHistory::getCreatedAt)
               .last("LIMIT " + limit);
        
        List<ChatHistory> list = list(wrapper);
        // 按时间正序返回
        list.sort((a, b) -> a.getCreatedAt().compareTo(b.getCreatedAt()));
        return list;
    }
    
    /**
     * 获取会话的所有消息
     */
    public List<ChatHistory> getSessionMessages(String sessionId) {
        LambdaQueryWrapper<ChatHistory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ChatHistory::getSessionId, sessionId)
               .orderByAsc(ChatHistory::getCreatedAt);
        return list(wrapper);
    }
    
    /**
     * 获取或创建会话ID
     */
    public String getOrCreateSessionId(Integer userId) {
        LambdaQueryWrapper<ChatHistory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ChatHistory::getUserId, userId)
               .orderByDesc(ChatHistory::getCreatedAt)
               .last("LIMIT 1");
        
        ChatHistory lastChat = getOne(wrapper);
        if (lastChat != null && lastChat.getSessionId() != null) {
            return lastChat.getSessionId();
        }
        
        return UUID.randomUUID().toString();
    }
    
    /**
     * 清理旧消息，每个用户最多保留指定数量的消息
     */
    private void cleanOldMessages(Integer userId) {
        // 获取用户消息总数
        LambdaQueryWrapper<ChatHistory> countWrapper = new LambdaQueryWrapper<>();
        countWrapper.eq(ChatHistory::getUserId, userId);
        long count = count(countWrapper);
        
        // 如果超过50条，删除最旧的
        if (count > 50) {
            LambdaQueryWrapper<ChatHistory> deleteWrapper = new LambdaQueryWrapper<>();
            deleteWrapper.eq(ChatHistory::getUserId, userId)
                         .orderByAsc(ChatHistory::getCreatedAt)
                         .last("LIMIT " + (count - 50));
            remove(deleteWrapper);
        }
    }
    
    /**
     * 清空用户的所有对话记录
     */
    @Transactional
    public void clearUserMessages(Integer userId) {
        LambdaQueryWrapper<ChatHistory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ChatHistory::getUserId, userId);
        remove(wrapper);
    }
    
    /**
     * 清空会话的所有记录
     */
    @Transactional
    public void clearSessionMessages(String sessionId) {
        LambdaQueryWrapper<ChatHistory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ChatHistory::getSessionId, sessionId);
        remove(wrapper);
    }
    
    /**
     * 获取用户对话统计
     */
    public UserChatStats getUserStats(Integer userId) {
        LambdaQueryWrapper<ChatHistory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ChatHistory::getUserId, userId);
        
        long totalMessages = count(wrapper);
        long userMessages = count(wrapper.clone().eq(ChatHistory::getRole, "user"));
        long assistantMessages = count(wrapper.clone().eq(ChatHistory::getRole, "assistant"));
        
        // 获取最后对话时间
        wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ChatHistory::getUserId, userId)
               .orderByDesc(ChatHistory::getCreatedAt)
               .last("LIMIT 1");
        ChatHistory lastChat = getOne(wrapper);
        
        UserChatStats stats = new UserChatStats();
        stats.setTotalMessages((int) totalMessages);
        stats.setUserMessages((int) userMessages);
        stats.setAssistantMessages((int) assistantMessages);
        stats.setLastChatTime(lastChat != null ? lastChat.getCreatedAt() : null);
        
        return stats;
    }
    
    /**
     * 用户对话统计内部类
     */
    public static class UserChatStats {
        private int totalMessages;
        private int userMessages;
        private int assistantMessages;
        private LocalDateTime lastChatTime;
        
        // getters and setters
        public int getTotalMessages() { return totalMessages; }
        public void setTotalMessages(int totalMessages) { this.totalMessages = totalMessages; }
        public int getUserMessages() { return userMessages; }
        public void setUserMessages(int userMessages) { this.userMessages = userMessages; }
        public int getAssistantMessages() { return assistantMessages; }
        public void setAssistantMessages(int assistantMessages) { this.assistantMessages = assistantMessages; }
        public LocalDateTime getLastChatTime() { return lastChatTime; }
        public void setLastChatTime(LocalDateTime lastChatTime) { this.lastChatTime = lastChatTime; }
    }
}