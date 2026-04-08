package com.zekai.aidemo.service;

import com.zekai.aidemo.entity.DocumentVector;
import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.model.embedding.EmbeddingModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class VectorEmbeddingService {

    @Autowired
    private EmbeddingModel embeddingModel;

    @Autowired
    private RedisVectorStore redisVectorStore;

    @Autowired
    private TextSplitterService textSplitterService;

    /**
     * 处理文档并存储向量
     */
    public List<DocumentVector> processDocument(String documentId, String fileName, String fileType, String content) {
        List<DocumentVector> vectors = new ArrayList<>();

        // 1. 分割文本
        List<String> chunks = textSplitterService.splitText(content);
        int totalChunks = chunks.size();

        // 限制最大块数
        int maxChunks = 500;
        if (totalChunks > maxChunks) {
            System.err.println("警告：文本块过多(" + totalChunks + ")，限制为 " + maxChunks);
            chunks = chunks.subList(0, maxChunks);
            totalChunks = maxChunks;
        }

        System.out.println("开始处理 " + totalChunks + " 个文本块");

        // 2. 分批处理
        int batchSize = 5; // 每批处理5个块
        AtomicInteger processedCount = new AtomicInteger(0);

        for (int i = 0; i < totalChunks; i += batchSize) {
            int end = Math.min(i + batchSize, totalChunks);
            List<String> batch = chunks.subList(i, end);

            for (int j = 0; j < batch.size(); j++) {
                String chunk = batch.get(j);
                int chunkIndex = i + j;

                try {
                    // 如果内容太长，截断
                    if (chunk.length() > 2000) {
                        chunk = chunk.substring(0, 2000);
                    }

                    // 生成向量
                    Embedding embedding = embeddingModel.embed(chunk).content();
                    float[] vectorArray = embedding.vector();

                    // 转换为 Double[]
                    Double[] doubleVector = new Double[vectorArray.length];
                    for (int k = 0; k < vectorArray.length; k++) {
                        doubleVector[k] = (double) vectorArray[k];
                    }

                    // 创建向量对象
                    DocumentVector vector = new DocumentVector();
                    vector.setId(UUID.randomUUID().toString());
                    vector.setDocumentId(documentId);
                    vector.setFileName(fileName);
                    vector.setFileType(fileType);
                    vector.setContent(chunk);
                    vector.setChunkIndex(String.valueOf(chunkIndex));
                    vector.setVector(doubleVector);
                    vector.setCreatedAt(LocalDateTime.now());

                    // 存储到 Redis
                    redisVectorStore.storeVector(vector);
                    vectors.add(vector);

                    int current = processedCount.incrementAndGet();
                    if (current % 10 == 0) {
                        System.out.println("进度: " + current + "/" + totalChunks);
                    }

                } catch (Exception e) {
                    System.err.println("处理第 " + (chunkIndex + 1) + " 块失败: " + e.getMessage());
                }
            }

            // 每批后休息一下，避免过度占用CPU
            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }

        // 存储文档元数据
        java.util.Map<String, Object> meta = new java.util.HashMap<>();
        meta.put("documentId", documentId);
        meta.put("fileName", fileName);
        meta.put("fileType", fileType);
        meta.put("chunkCount", vectors.size());
        meta.put("createdAt", LocalDateTime.now().toString());
        redisVectorStore.storeDocumentMeta(documentId, meta);

        System.out.println("文档处理完成，共生成 " + vectors.size() + " 个向量");
        return vectors;
    }

    /**
     * 删除文档的所有向量
     */
    public void deleteDocumentVectors(String documentId) {
        try {
            System.out.println("开始删除文档 " + documentId + " 的向量");
            redisVectorStore.deleteDocumentVectors(documentId);
            System.out.println("文档 " + documentId + " 的向量已删除");
        } catch (Exception e) {
            System.err.println("删除文档向量失败: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("删除文档向量失败: " + e.getMessage(), e);
        }
    }

    /**
     * 获取文档信息
     */
    public java.util.Map<String, Object> getDocumentInfo(String documentId) {
        return redisVectorStore.getDocumentMeta(documentId);
    }

    /**
     * 获取所有文档信息
     */
    public List<java.util.Map<String, Object>> getAllDocumentsInfo() {
        return redisVectorStore.getAllDocumentsInfo();
    }

    /**
     * 获取向量总数
     */
    public long getTotalVectorCount() {
        return redisVectorStore.getTotalVectorCount();
    }

    /**
     * 搜索相似文档
     */
    public List<DocumentVector> searchSimilar(String query, int topK) {
        List<DocumentVector> results = new ArrayList<>();

        try {
            // 1. 生成查询向量
            Embedding queryEmbedding = embeddingModel.embed(query).content();
            float[] queryVectorArray = queryEmbedding.vector();

            // 转换为 Double[]
            Double[] queryVector = new Double[queryVectorArray.length];
            for (int i = 0; i < queryVectorArray.length; i++) {
                queryVector[i] = (double) queryVectorArray[i];
            }

            // 2. 使用 Redis 搜索相似向量
            results = redisVectorStore.searchSimilarVectors(queryVector, topK);

            System.out.println("找到 " + results.size() + " 条相关结果");

        } catch (Exception e) {
            System.err.println("搜索失败: " + e.getMessage());
            e.printStackTrace();
        }

        return results;
    }
}