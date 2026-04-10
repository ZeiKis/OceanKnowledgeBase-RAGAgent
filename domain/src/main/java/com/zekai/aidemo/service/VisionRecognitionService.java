package com.zekai.aidemo.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.zekai.aidemo.dto.ImageRecognitionResult;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

@Service
public class VisionRecognitionService {

    private final HttpClient httpClient = HttpClient.newHttpClient();
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Value("${app.vision.api-key:}")
    private String apiKey;

    @Value("${app.vision.base-url:https://dashscope.aliyuncs.com/compatible-mode/v1}")
    private String baseUrl;

    @Value("${app.vision.model-name:qwen-vl-max}")
    private String modelName;

    public ImageRecognitionResult recognize(MultipartFile file) throws Exception {
        validateFile(file);
        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException("视觉模型 API Key 未配置，请检查 app.vision.api-key 或环境变量 VISION_API_KEY");
        }

        String contentType = file.getContentType();
        if (contentType == null || contentType.isBlank()) {
            contentType = guessContentType(file.getOriginalFilename());
        }
        if (contentType == null || contentType.isBlank()) {
            contentType = MediaType.APPLICATION_OCTET_STREAM_VALUE;
        }

        String dataUrl = "data:" + contentType + ";base64," + Base64.getEncoder().encodeToString(file.getBytes());
        String prompt = "请识别这张图片中的海洋生物，只返回严格 JSON，包含以下字段：\n" +
                "- speciesName: 英文学名（如 Octopus vulgaris）\n" +
                "- speciesNameZh: 中文名称（如 章鱼、普通章鱼）\n" +
                "- confidence: 置信度（0 到 1 之间的小数）\n" +
                "- candidates: 候选学名数组（最多 5 个英文学名）\n" +
                "- reason: 一句简短的识别依据说明\n" +
                "如果不是海洋生物，请 speciesName 置为 null，speciesNameZh 置为 \"不是海洋生物\"，confidence 置为 0，candidates 置为空数组。";

        ObjectNode root = objectMapper.createObjectNode();
        root.put("model", modelName);
        root.put("temperature", 0.2);

        ArrayNode messages = root.putArray("messages");
        ObjectNode message = objectMapper.createObjectNode();
        message.put("role", "user");

        ArrayNode content = message.putArray("content");
        ObjectNode textItem = objectMapper.createObjectNode();
        textItem.put("type", "text");
        textItem.put("text", prompt);
        content.add(textItem);

        ObjectNode imageItem = objectMapper.createObjectNode();
        imageItem.put("type", "image_url");
        ObjectNode imageUrl = imageItem.putObject("image_url");
        imageUrl.put("url", dataUrl);
        content.add(imageItem);

        messages.add(message);

        String requestBody = root.toString();


        //  https://dashscope.aliyuncs.com/compatible-mode/v1/chat/completions
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(normalizeBaseUrl(baseUrl) + "/chat/completions"))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + apiKey)
                .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            throw new RuntimeException("视觉模型调用失败: HTTP " + response.statusCode() + " - " + response.body());
        }

        JsonNode responseRoot = objectMapper.readTree(response.body());
        JsonNode contentNode = responseRoot.path("choices").path(0).path("message").path("content");
        String responseText = contentNode.isTextual() ? contentNode.asText() : contentNode.toString();

        return parseRecognitionResult(responseText);
    }

    private void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("图片不能为空");
        }
        if (file.getSize() > 10L * 1024 * 1024) {
            throw new IllegalArgumentException("图片大小不能超过 10MB");
        }
    }

    private ImageRecognitionResult parseRecognitionResult(String content) throws Exception {
        String jsonText = extractJson(content);
        JsonNode node = objectMapper.readTree(jsonText);

        String speciesName = node.path("speciesName").isNull() ? null : node.path("speciesName").asText(null);
        String speciesNameZh = node.path("speciesNameZh").asText(null);
        Double confidence = node.path("confidence").isNumber() ? node.path("confidence").asDouble() : 0D;

        List<String> candidates = new ArrayList<>();
        JsonNode candidatesNode = node.path("candidates");
        if (candidatesNode.isArray()) {
            for (JsonNode item : candidatesNode) {
                if (item != null && !item.isNull()) {
                    candidates.add(item.asText());
                }
            }
        }

        String reason = node.path("reason").asText("");
        return new ImageRecognitionResult(speciesName, speciesNameZh, confidence, candidates, reason);
    }

    private String extractJson(String content) {
        if (content == null || content.isBlank()) {
            throw new IllegalArgumentException("视觉模型返回为空");
        }

        String trimmed = content.trim();
        if (trimmed.startsWith("```")) {
            int start = trimmed.indexOf('{');
            int end = trimmed.lastIndexOf('}');
            if (start >= 0 && end > start) {
                return trimmed.substring(start, end + 1);
            }
        }

        int start = trimmed.indexOf('{');
        int end = trimmed.lastIndexOf('}');
        if (start >= 0 && end > start) {
            return trimmed.substring(start, end + 1);
        }
        throw new IllegalArgumentException("无法解析视觉模型返回内容: " + content);
    }

    private String normalizeBaseUrl(String value) {
        String normalized = value == null ? "" : value.trim();
        while (normalized.endsWith("/")) {
            normalized = normalized.substring(0, normalized.length() - 1);
        }
        return normalized;
    }

    private String guessContentType(String fileName) {
        if (fileName == null) {
            return "";
        }
        String lower = fileName.toLowerCase();
        if (lower.endsWith(".jpg") || lower.endsWith(".jpeg")) {
            return "image/jpeg";
        }
        if (lower.endsWith(".png")) {
            return "image/png";
        }
        if (lower.endsWith(".webp")) {
            return "image/webp";
        }
        if (lower.endsWith(".gif")) {
            return "image/gif";
        }
        return "";
    }
}