package com.zekai.aidemo.memory;

import com.zekai.aidemo.entity.ChatHistory;
import com.zekai.aidemo.service.ChatHistoryService;
import com.zekai.aidemo.service.SummarizerService;
import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.data.message.SystemMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.memory.ChatMemory;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 基于数据库的聊天记忆实现，带智能摘要压缩机制。
 * 当消息数超过阈值时，自动将旧消息压缩为摘要，以 SystemMessage 形式保留上下文。
 */
public class DatabaseChatMemory implements ChatMemory {

    private static final int SUMMARIZE_THRESHOLD = 25;
    private static final int KEEP_RECENT = 10;

    private final Object memoryId;
    private final ChatHistoryService chatHistoryService;
    private final SummarizerService summarizerService;
    private final int maxMessages;

    public DatabaseChatMemory(Object memoryId, ChatHistoryService chatHistoryService,
                              SummarizerService summarizerService, int maxMessages) {
        this.memoryId = memoryId;
        this.chatHistoryService = chatHistoryService;
        this.summarizerService = summarizerService;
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

            maybeSummarize(userId);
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

    private void maybeSummarize(Integer userId) {
        try {
            long totalCount = chatHistoryService.getMessageCount(userId);
            if (totalCount <= SUMMARIZE_THRESHOLD) {
                return;
            }

            List<ChatHistory> allMessages = chatHistoryService.getAllMessages(userId);
            if (allMessages.size() <= SUMMARIZE_THRESHOLD) {
                return;
            }

            int splitIndex = allMessages.size() - KEEP_RECENT;
            if (splitIndex <= 5) {
                return; // 太少了不值得摘要
            }

            List<ChatHistory> toSummarize = allMessages.subList(0, splitIndex);
            List<ChatHistory> toKeep = allMessages.subList(splitIndex, allMessages.size());

            // 构建摘要文本：包含已有的摘要和旧消息
            String existingSummary = extractExistingSummary(toSummarize);
            String conversationText = buildConversationText(toSummarize);
            String combinedText = existingSummary.isEmpty()
                    ? conversationText
                    : "【之前摘要】" + existingSummary + "\n\n【后续对话】" + conversationText;

            String summary = summarizerService.summarize(combinedText);
            if (summary == null || summary.isBlank()) {
                return;
            }

            // 删除旧消息，写入新摘要
            Long lastSummarizedId = toSummarize.get(toSummarize.size() - 1).getId();
            chatHistoryService.deleteMessagesUpToId(userId, lastSummarizedId);

            // 摘要以 system 角色存入
            ChatHistory summaryRow = new ChatHistory();
            summaryRow.setUserId(userId);
            summaryRow.setSessionId(toKeep.get(0).getSessionId());
            summaryRow.setRole("system");
            summaryRow.setContent("【对话历史摘要】" + summary);
            summaryRow.setTokensUsed(0);
            chatHistoryService.save(summaryRow);

            System.out.println("对话摘要完成: userId=" + userId
                    + ", 压缩 " + toSummarize.size() + " 条 → 1 条摘要，保留最近 " + toKeep.size() + " 条");
        } catch (Exception e) {
            System.err.println("对话摘要失败 (userId=" + userId + "): " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * 提取已有摘要（SystemMessage），避免重复摘要丢失旧上下文
     */
    private String extractExistingSummary(List<ChatHistory> messages) {
        StringBuilder sb = new StringBuilder();
        for (ChatHistory msg : messages) {
            if ("system".equals(msg.getRole()) && msg.getContent() != null
                    && msg.getContent().startsWith("【对话历史摘要】")) {
                if (sb.length() > 0) sb.append("\n");
                sb.append(msg.getContent().replace("【对话历史摘要】", ""));
            }
        }
        return sb.toString();
    }

    private String buildConversationText(List<ChatHistory> messages) {
        StringBuilder sb = new StringBuilder();
        for (ChatHistory msg : messages) {
            // 跳过已有的摘要消息，只拼接真实对话
            if ("system".equals(msg.getRole()) && msg.getContent() != null
                    && msg.getContent().startsWith("【对话历史摘要】")) {
                continue;
            }
            String speaker = "user".equals(msg.getRole()) ? "用户" : "助手";
            sb.append(speaker).append("：").append(msg.getContent()).append("\n");
        }
        return sb.toString();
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
