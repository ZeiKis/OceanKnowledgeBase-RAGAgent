package com.zekai.aidemo.controller;

import com.zekai.aidemo.entity.DocumentVector;
import com.zekai.aidemo.entity.KnowledgeDocument;
import com.zekai.aidemo.service.KnowledgeBaseService;
import com.zekai.aidemo.service.RedisVectorStore;
import com.zekai.aidemo.service.VectorEmbeddingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/knowledge")
@CrossOrigin
public class KnowledgeBaseController {

    @Autowired
    private KnowledgeBaseService knowledgeBaseService;

    @Autowired
    private VectorEmbeddingService vectorEmbeddingService;

    /**
     * 上传文档
     */
    @PostMapping("/upload")
    public Map<String, Object> uploadDocument(@RequestParam("file") MultipartFile file) {
        Map<String, Object> result = new HashMap<>();
        try {
            KnowledgeDocument document = knowledgeBaseService.uploadDocument(file);
            result.put("code", 200);
            result.put("data", document);
            result.put("message", "上传成功，正在处理中");
        } catch (Exception e) {
            result.put("code", 500);
            result.put("message", e.getMessage());
            e.printStackTrace();
        }
        return result;
    }

    /**
     * 获取所有文档（包括处理中和失败的）
     */
    @GetMapping("/documents")
    public Map<String, Object> getAllDocuments() {
        Map<String, Object> result = new HashMap<>();
        try {
            List<KnowledgeDocument> documents = knowledgeBaseService.getAllDocuments();
            result.put("code", 200);
            result.put("data", documents);
            result.put("message", "success");
            result.put("total", documents.size());
        } catch (Exception e) {
            result.put("code", 500);
            result.put("message", e.getMessage());
            e.printStackTrace();
        }
        return result;
    }

    /**
     * 获取已完成的文档
     */
    @GetMapping("/documents/completed")
    public Map<String, Object> getCompletedDocuments() {
        Map<String, Object> result = new HashMap<>();
        try {
            List<KnowledgeDocument> documents = knowledgeBaseService.getCompletedDocuments();
            result.put("code", 200);
            result.put("data", documents);
            result.put("message", "success");
        } catch (Exception e) {
            result.put("code", 500);
            result.put("message", e.getMessage());
        }
        return result;
    }

    /**
     * 删除文档
     */
    @DeleteMapping("/documents/{id}")
    public Map<String, Object> deleteDocument(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        try {
            boolean success = knowledgeBaseService.deleteDocument(id);
            if (success) {
                result.put("code", 200);
                result.put("message", "删除成功");
            } else {
                result.put("code", 404);
                result.put("message", "文档不存在");
            }
        } catch (Exception e) {
            result.put("code", 500);
            result.put("message", e.getMessage());
        }
        return result;
    }

    @Autowired
    private RedisVectorStore redisVectorStore;

    // ... 其他方法 ...

    /**
     * 检查 Redis 中的数据
     */
    @GetMapping("/redis/check/{documentId}")
    public Map<String, Object> checkRedis(@PathVariable String documentId) {
        Map<String, Object> result = new HashMap<>();
        try {
            // 获取文档元数据
            Map<String, Object> meta = redisVectorStore.getDocumentMeta(documentId);

            // 获取文档的所有向量
            var vectors = redisVectorStore.getDocumentVectors(documentId);

            // 获取所有文档ID
            var allIds = redisVectorStore.getAllDocumentIds();

            result.put("code", 200);
            result.put("documentMeta", meta);
            result.put("vectorCount", vectors.size());
            result.put("allDocumentIds", allIds);
            result.put("firstVector", vectors.isEmpty() ? null : vectors.get(0));
            result.put("message", "Redis 数据检查成功");

        } catch (Exception e) {
            result.put("code", 500);
            result.put("message", e.getMessage());
            e.printStackTrace();
        }
        return result;
    }

    /**
     * 获取 Redis 统计信息
     */
    @GetMapping("/redis/stats")
    public Map<String, Object> getRedisStats() {
        Map<String, Object> result = new HashMap<>();
        try {
            long totalVectors = redisVectorStore.getTotalVectorCount();
            var allDocs = redisVectorStore.getAllDocumentsInfo();

            result.put("code", 200);
            result.put("totalVectors", totalVectors);
            result.put("totalDocuments", allDocs.size());
            result.put("documents", allDocs);
            result.put("message", "Redis 统计成功");

        } catch (Exception e) {
            result.put("code", 500);
            result.put("message", e.getMessage());
            e.printStackTrace();
        }
        return result;
    }

    /**
     * 搜索相似内容
     */
    @GetMapping("/search")
    public Map<String, Object> search(@RequestParam String query, @RequestParam(defaultValue = "5") int topK) {
        Map<String, Object> result = new HashMap<>();
        try {
            List<DocumentVector> results = vectorEmbeddingService.searchSimilar(query, topK);

            result.put("code", 200);
            result.put("query", query);
            result.put("results", results);
            result.put("count", results.size());
            result.put("message", "搜索成功");
        } catch (Exception e) {
            result.put("code", 500);
            result.put("message", e.getMessage());
            e.printStackTrace();
        }
        return result;
    }
}