package com.zekai.aidemo.memory;

import com.zekai.aidemo.service.ChatHistoryService;
import dev.langchain4j.memory.chat.ChatMemoryProvider;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 数据库聊天记忆提供者
 */
public class DatabaseChatMemoryProvider implements ChatMemoryProvider {

    private final ChatHistoryService chatHistoryService;
    private final int maxMessages;
    private final Map<Object, DatabaseChatMemory> memories = new ConcurrentHashMap<>();

    public DatabaseChatMemoryProvider(ChatHistoryService chatHistoryService, int maxMessages) {
        this.chatHistoryService = chatHistoryService;
        this.maxMessages = maxMessages;
    }

    @Override
    public DatabaseChatMemory get(Object memoryId) {
        return memories.computeIfAbsent(memoryId, id ->
                new DatabaseChatMemory(id, chatHistoryService, maxMessages)
        );
    }
}