package com.zekai.aidemo.controller;

import com.zekai.aidemo.dto.RagEvalResult;
import com.zekai.aidemo.dto.RagTestData;
import com.zekai.aidemo.service.RagEvaluationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/evaluation")
@CrossOrigin
public class RagEvaluationController {

    @Autowired
    private RagEvaluationService ragEvaluationService;

    /**
     * 获取测试数据集
     */
    @GetMapping("/test-data")
    public Map<String, Object> getTestData() {
        Map<String, Object> result = new HashMap<>();
        try {
            List<RagTestData> data = ragEvaluationService.getTestData();
            result.put("code", 200);
            result.put("data", data);
            result.put("total", data.size());
            result.put("message", "success");
        } catch (Exception e) {
            result.put("code", 500);
            result.put("message", e.getMessage());
        }
        return result;
    }

    /**
     * 运行 RAG 检索准确度评估
     * @param topK 检索返回数量，默认5
     */
    @GetMapping("/run")
    public Map<String, Object> runEvaluation(@RequestParam(defaultValue = "5") int topK) {
        Map<String, Object> result = new HashMap<>();
        try {
            RagEvalResult evalResult = ragEvaluationService.evaluate(topK);
            result.put("code", 200);
            result.put("data", evalResult);
            result.put("message", "评估完成");
        } catch (Exception e) {
            result.put("code", 500);
            result.put("message", e.getMessage());
            e.printStackTrace();
        }
        return result;
    }
}
