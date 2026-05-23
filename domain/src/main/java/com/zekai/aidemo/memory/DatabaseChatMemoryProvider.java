package com.zekai.aidemo.memory;

import com.zekai.aidemo.service.ChatHistoryService;
import com.zekai.aidemo.service.SummarizerService;
import dev.langchain4j.memory.chat.ChatMemoryProvider;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 数据库聊天记忆提供者，集成摘要压缩能力
 */
public class DatabaseChatMemoryProvider implements ChatMemoryProvider {

    private final ChatHistoryService chatHistoryService;
    private final SummarizerService summarizerService;
    private final int maxMessages;
    private final Map<Object, DatabaseChatMemory> memories = new ConcurrentHashMap<>();

    public DatabaseChatMemoryProvider(ChatHistoryService chatHistoryService,
                                      SummarizerService summarizerService, int maxMessages) {
        this.chatHistoryService = chatHistoryService;
        this.summarizerService = summarizerService;
        this.maxMessages = maxMessages;
    }

    @Override
    public DatabaseChatMemory get(Object memoryId) {
        return memories.computeIfAbsent(memoryId, id ->
                new DatabaseChatMemory(id, chatHistoryService, summarizerService, maxMessages)
        );
    }
}