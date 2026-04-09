package com.zekai.aidemo.controller;

import com.zekai.aidemo.dto.ImageQaResponse;
import com.zekai.aidemo.service.ImageQuestionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/image-qa")
@CrossOrigin
public class ImageQuestionController {

    @Autowired
    private ImageQuestionService imageQuestionService;

    @PostMapping("/analyze")
    public Map<String, Object> analyze(@RequestParam("file") MultipartFile file) {
        Map<String, Object> result = new HashMap<>();
        try {
            ImageQaResponse response = imageQuestionService.analyze(file);
            result.put("code", 200);
            result.put("message", "识别成功");
            result.put("data", response);
        } catch (Exception e) {
            result.put("code", 500);
            result.put("message", e.getMessage());
        }
        return result;
    }
}