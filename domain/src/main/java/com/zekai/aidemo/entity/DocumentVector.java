package com.zekai.aidemo.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class DocumentVector {
    private String id;              // 向量ID
    private String documentId;      // 文档ID
    private String fileName;        // 文件名
    private String fileType;        // 文件类型
    private String content;         // 文本内容
    private String chunkIndex;      // 分块索引
    private Double[] vector;        // 向量数据
    private Double score;           // 相似度分数
    private LocalDateTime createdAt; // 创建时间
}