package com.zekai.aidemo.service;

import dev.langchain4j.model.chat.ChatLanguageModel;
import org.springframework.stereotype.Service;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class SummarizerService {

    private final ChatLanguageModel chatLanguageModel;

    private static final String SUMMARIZE_PROMPT = """
            请将以下对话历史压缩为一份简洁的摘要（3-6句），要求：
            1. 以连贯叙事方式呈现，而非逐条复述
            2. 保留用户的关键偏好、已讨论过的海洋生物名称、重要事实和决策
            3. 省略问候、感谢等社交性对话
            4. 仅使用中文

            对话历史：
            %s

            摘要：""";

    public SummarizerService(ChatLanguageModel chatLanguageModel) {
        this.chatLanguageModel = chatLanguageModel;
    }

    public String summarize(String conversationText) {
        if (conversationText == null || conversationText.isBlank()) {
            return "";
        }
        String prompt = String.format(SUMMARIZE_PROMPT, conversationText);
        try {
            return chatLanguageModel.chat(prompt);
        } catch (Exception e) {
            log.error("对话摘要生成失败: " + e.getMessage());
            return "";
        }
    }
}
