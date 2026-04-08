package com.zekai.aidemo.memory;

import com.zekai.aidemo.entity.ChatHistory;
import com.zekai.aidemo.service.ChatHistoryService;
import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.data.message.SystemMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.memory.ChatMemory;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 基于数据库的聊天记忆实现
 */
public class DatabaseChatMemory implements ChatMemory {

    private final Object memoryId;//记忆编号
    private final ChatHistoryService chatHistoryService;//数据库业务逻辑类
    private final int maxMessages;//最大记忆记录数

    public DatabaseChatMemory(Object memoryId, ChatHistoryService chatHistoryService, int maxMessages) {
        this.memoryId = memoryId;
        this.chatHistoryService = chatHistoryService;
        this.maxMessages = maxMessages;
    }

    @Override
    public Object id() {
        return memoryId;
    }

    @Override
    public void add(ChatMessage message) {
        try {
            Integer userId = (Integer) memoryId;
            String role = getRoleString(message);
            String content = message.text();

            chatHistoryService.saveMessage(userId, role, content, null);
        } catch (Exception e) {
            System.err.println("保存消息失败: " + e.getMessage());
        }
    }

    @Override
    public List<ChatMessage> messages() {
        try {
            Integer userId = (Integer) memoryId;
            List<ChatHistory> histories = chatHistoryService.getRecentMessages(userId, maxMessages);

            return histories.stream()
                    .filter(history -> history != null && history.getContent() != null)
                    .map(this::convertToChatMessage)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            System.err.println("获取消息失败: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    @Override
    public void clear() {
        try {
            Integer userId = (Integer) memoryId;
            chatHistoryService.clearUserMessages(userId);
        } catch (Exception e) {
            System.err.println("清空消息失败: " + e.getMessage());
        }
    }

    private String getRoleString(ChatMessage message) {
        if (message instanceof UserMessage) {
            return "user";
        } else if (message instanceof AiMessage) {
            return "assistant";
        } else if (message instanceof SystemMessage) {
            return "system";
        }
        return "unknown";
    }

    private ChatMessage convertToChatMessage(ChatHistory history) {
        if (history.getContent() == null) {
            return null;
        }

        switch (history.getRole()) {
            case "user":
                return UserMessage.from(history.getContent());
            case "assistant":
                return AiMessage.from(history.getContent());
            case "system":
                return SystemMessage.from(history.getContent());
            default:
                return UserMessage.from(history.getContent());
        }
    }
}