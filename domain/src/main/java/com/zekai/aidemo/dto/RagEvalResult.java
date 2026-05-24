package com.zekai.aidemo.dto;

import lombok.Data;
import java.util.List;
import java.util.Map;

@Data
public class RagEvalResult {
    private double hitRate;
    private double mrr;
    private double avgPrecisionAtK;
    private int totalQuestions;
    private int totalHits;
    private int topK;
    private List<QuestionResult> details;
    private Map<String, CategoryResult> categoryBreakdown;

    @Data
    public static class QuestionResult {
        private String question;
        private String category;
        private List<String> expectedKeywords;
        private List<RetrievedItem> retrievedChunks;
        private boolean hit;
        private Integer rankOfFirstHit;
        private List<String> matchedKeywords;
    }

    @Data
    public static class RetrievedItem {
        private String content;
        private double score;
        private String fileName;
    }

    @Data
    public static class CategoryResult {
        private int count;
        private int hits;
        private double hitRate;
    }
}
