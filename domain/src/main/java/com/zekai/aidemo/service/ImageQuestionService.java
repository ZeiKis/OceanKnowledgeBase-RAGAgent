package com.zekai.aidemo.service;

import com.zekai.aidemo.config.AiConfig;
import com.zekai.aidemo.dto.ImageQaResponse;
import com.zekai.aidemo.dto.ImageRecognitionResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class ImageQuestionService {

    @Autowired
    private VisionRecognitionService visionRecognitionService;

    @Autowired
    private AiConfig.KnowledgeToolAssistant knowledgeToolAssistant;

    public ImageQaResponse analyze(MultipartFile file) throws Exception {
        ImageRecognitionResult recognition = visionRecognitionService.recognize(file);

        // 保留该字段以兼容现有前端结构，当前模式不再返回原始匹配片段
        List<Map<String, Object>> matchedDocuments = new ArrayList<>();
        String knowledgeSummary;
        String fallbackMessage = null;

        if (recognition.getSpeciesName() == null || recognition.getSpeciesName().isBlank()) {
            knowledgeSummary = "未识别到明确的海洋生物。";
            fallbackMessage = "图片中的目标不够明确，请尝试换一张更清晰的图片，或补充描述生物特征。";
        } else {
            String llmSummary = generateKnowledgeSummaryWithLlm(recognition);
            if (llmSummary != null && !llmSummary.isBlank()) {
                knowledgeSummary = llmSummary;
                fallbackMessage = buildFallbackMessageBySummary(knowledgeSummary);
            } else {
                String displayName = getDisplayName(recognition);
                knowledgeSummary = "识别到 " + displayName + "，但知识整合服务暂时不可用。";
                fallbackMessage = "请稍后重试，或在聊天页继续提问该物种。";
            }
        }

        return new ImageQaResponse(
                recognition.getSpeciesName(),
                recognition.getSpeciesNameZh(),
                recognition.getConfidence(),
                recognition.getCandidates(),
                recognition.getReason(),
                knowledgeSummary,
                matchedDocuments,
                fallbackMessage
        );
    }

    private String getDisplayName(ImageRecognitionResult recognition) {
        if (recognition.getSpeciesNameZh() != null && !recognition.getSpeciesNameZh().isBlank()) {
            return recognition.getSpeciesNameZh();
        }
        return recognition.getSpeciesName() == null ? "未知物种" : recognition.getSpeciesName();
    }

    private String buildKeywordText(ImageRecognitionResult recognition) {
        List<String> keywords = new ArrayList<>();

        if (recognition.getSpeciesNameZh() != null && !recognition.getSpeciesNameZh().isBlank()) {
            String[] aliases = recognition.getSpeciesNameZh().split("[、,，/\\s]+");
            for (String alias : aliases) {
                String trimmed = alias == null ? "" : alias.trim();
                if (!trimmed.isEmpty()) {
                    keywords.add(trimmed);
                }
            }
        }

        if (keywords.isEmpty()) {
            return getDisplayName(recognition);
        }

        return String.join("、", keywords);
    }

    private String generateKnowledgeSummaryWithLlm(ImageRecognitionResult recognition) {
        try {
            String displayName = getDisplayName(recognition);
            String keywordText = buildKeywordText(recognition);

            String prompt = "请根据以下物种生成知识总结，并主动调用工具检索知识库。\n"
                    + "识别物种中文名：" + displayName + "\n"
                    + "识别物种英文名：" + (recognition.getSpeciesName() == null ? "" : recognition.getSpeciesName()) + "\n"
                    + "检索关键词：" + keywordText + "\n"
                    + "请严格仅输出与该物种直接相关的信息，不要输出无关物种。";

            return knowledgeToolAssistant.compose(prompt);
        } catch (Exception e) {
            log.error("LLM工具整合失败: " + e.getMessage());
            return "";
        }
    }

    private String buildFallbackMessageBySummary(String summary) {
        if (summary == null || summary.isBlank()) {
            return "知识摘要生成失败，请稍后重试。";
        }

        String normalized = summary.toLowerCase();
        if (normalized.contains("暂无")
                || normalized.contains("未找到")
                || normalized.contains("没有")
                || normalized.contains("未能")
                || normalized.contains("不包含")
                || normalized.contains("无相关")) {
            return "知识库暂未命中该物种的详细资料，建议补充别名或稍后重试。";
        }

        return "已命中知识库内容";
    }
}