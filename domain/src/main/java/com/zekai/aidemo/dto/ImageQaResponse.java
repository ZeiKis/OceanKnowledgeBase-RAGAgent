package com.zekai.aidemo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ImageQaResponse {

    private String speciesName;
        private String speciesNameZh;
    private Double confidence;
    private List<String> candidates;
    private String reason;
    private String knowledgeSummary;
    private List<Map<String, Object>> matchedDocuments;
    private String fallbackMessage;
}