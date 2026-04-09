package com.zekai.aidemo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ImageRecognitionResult {

    private String speciesName;
    private String speciesNameZh;
    private Double confidence;
    private List<String> candidates;
    private String reason;
}