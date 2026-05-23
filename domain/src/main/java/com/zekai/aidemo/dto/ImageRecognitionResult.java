package com.zekai.aidemo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ImageRecognitionResult {

    private String speciesName;// 识别的物种名称
    private String speciesNameZh;// 识别的物种中文名称
    private Double confidence;// 识别的置信度
    private List<String> candidates;// 识别的候选结果
    private String reason;// 识别失败的原因
}