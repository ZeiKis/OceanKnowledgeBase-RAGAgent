package com.zekai.aidemo.dto;

import lombok.Data;
import java.util.List;

@Data
public class RagTestData {
    private String question;
    private List<String> expectedKeywords;
    private String category;
}
