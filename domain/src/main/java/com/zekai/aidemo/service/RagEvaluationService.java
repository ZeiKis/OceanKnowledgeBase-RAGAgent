package com.zekai.aidemo.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zekai.aidemo.dto.RagEvalResult;
import com.zekai.aidemo.dto.RagTestData;
import com.zekai.aidemo.entity.DocumentVector;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import lombok.extern.slf4j.Slf4j;

import javax.annotation.PostConstruct;
import java.io.InputStream;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class RagEvaluationService {

    @Autowired
    private VectorEmbeddingService vectorEmbeddingService;

    private List<RagTestData> testData = new ArrayList<>();

    @PostConstruct
    public void init() {
        try {
            ObjectMapper mapper = new ObjectMapper();
            InputStream is = getClass().getClassLoader()
                    .getResourceAsStream("rag/eval-test-data.json");
            if (is != null) {
                testData = mapper.readValue(is, new TypeReference<List<RagTestData>>() {});
                log.info("加载 RAG 测试数据: " + testData.size() + " 条");
            } else {
                log.error("RAG 测试数据文件未找到: rag/eval-test-data.json");
            }
        } catch (Exception e) {
            log.error("加载 RAG 测试数据失败: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * 获取测试数据集
     */
    public List<RagTestData> getTestData() {
        return testData;
    }

    /**
     * 运行评估
     * @param topK 检索返回的前 K 条结果
     */
    public RagEvalResult evaluate(int topK) {
        RagEvalResult result = new RagEvalResult();
        result.setTopK(topK);
        result.setTotalQuestions(testData.size());

        List<RagEvalResult.QuestionResult> details = new ArrayList<>();
        int totalHits = 0;
        double totalReciprocalRank = 0;
        double totalPrecision = 0;

        for (RagTestData data : testData) {
            RagEvalResult.QuestionResult qr = evaluateSingle(data, topK);
            details.add(qr);

            if (qr.isHit()) {
                totalHits++;
                totalReciprocalRank += 1.0 / qr.getRankOfFirstHit();
            }

            // Precision@K: 相关片段数 / K
            long relevantCount = qr.getRetrievedChunks().stream()
                    .filter(item -> containsAnyKeyword(item.getContent(), data.getExpectedKeywords()))
                    .count();
            totalPrecision += (double) relevantCount / topK;
        }

        result.setDetails(details);
        result.setTotalHits(totalHits);
        result.setHitRate(testData.isEmpty() ? 0 : (double) totalHits / testData.size());
        result.setMrr(testData.isEmpty() ? 0 : totalReciprocalRank / testData.size());
        result.setAvgPrecisionAtK(testData.isEmpty() ? 0 : totalPrecision / testData.size());
        result.setCategoryBreakdown(computeCategoryBreakdown(details));

        return result;
    }

    /**
     * 评估单个问题
     */
    private RagEvalResult.QuestionResult evaluateSingle(RagTestData data, int topK) {
        RagEvalResult.QuestionResult qr = new RagEvalResult.QuestionResult();
        qr.setQuestion(data.getQuestion());
        qr.setCategory(data.getCategory());
        qr.setExpectedKeywords(data.getExpectedKeywords());

        List<DocumentVector> retrieved = vectorEmbeddingService.searchSimilar(data.getQuestion(), topK);

        List<RagEvalResult.RetrievedItem> items = retrieved.stream()
                .map(v -> {
                    RagEvalResult.RetrievedItem item = new RagEvalResult.RetrievedItem();
                    item.setContent(v.getContent());
                    item.setScore(v.getScore() != null ? v.getScore() : 0);
                    item.setFileName(v.getFileName());
                    return item;
                })
                .collect(Collectors.toList());
        qr.setRetrievedChunks(items);

        // 判断命中：检索结果中任一 chunk 包含任意期望关键词
        boolean hit = false;
        Integer rank = null;
        List<String> matched = new ArrayList<>();

        for (int i = 0; i < items.size(); i++) {
            String chunkContent = items.get(i).getContent();
            if (chunkContent != null) {
                List<String> foundKeywords = findMatchedKeywords(chunkContent, data.getExpectedKeywords());
                if (!foundKeywords.isEmpty()) {
                    if (!hit) {
                        hit = true;
                        rank = i + 1; // 排名从1开始
                    }
                    matched.addAll(foundKeywords);
                }
            }
        }

        // 去重
        matched = new ArrayList<>(new LinkedHashSet<>(matched));

        qr.setHit(hit);
        qr.setRankOfFirstHit(rank);
        qr.setMatchedKeywords(matched);

        return qr;
    }

    /**
     * 计算各分类的命中率
     */
    private Map<String, RagEvalResult.CategoryResult> computeCategoryBreakdown(
            List<RagEvalResult.QuestionResult> details) {
        Map<String, RagEvalResult.CategoryResult> breakdown = new LinkedHashMap<>();

        for (RagEvalResult.QuestionResult detail : details) {
            String category = detail.getCategory() != null ? detail.getCategory() : "未分类";
            breakdown.computeIfAbsent(category, k -> {
                RagEvalResult.CategoryResult cr = new RagEvalResult.CategoryResult();
                cr.setCount(0);
                cr.setHits(0);
                return cr;
            });

            RagEvalResult.CategoryResult cr = breakdown.get(category);
            cr.setCount(cr.getCount() + 1);
            if (detail.isHit()) {
                cr.setHits(cr.getHits() + 1);
            }
        }

        // 计算每个分类的命中率
        for (RagEvalResult.CategoryResult cr : breakdown.values()) {
            cr.setHitRate(cr.getCount() == 0 ? 0 : (double) cr.getHits() / cr.getCount());
        }

        return breakdown;
    }

    /**
     * 检查文本是否包含任意关键词
     */
    private boolean containsAnyKeyword(String text, List<String> keywords) {
        if (text == null || keywords == null) {
            return false;
        }
        for (String keyword : keywords) {
            if (keyword != null && text.contains(keyword)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 找出文本中匹配的关键词列表
     */
    private List<String> findMatchedKeywords(String text, List<String> keywords) {
        List<String> matched = new ArrayList<>();
        if (text == null || keywords == null) {
            return matched;
        }
        for (String keyword : keywords) {
            if (keyword != null && text.contains(keyword)) {
                matched.add(keyword);
            }
        }
        return matched;
    }
}
