package com.zekai.aidemo.service;

import com.alibaba.fastjson.JSON;
import com.zekai.aidemo.entity.DocumentVector;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
public class RedisVectorStore {

    private static final String VECTOR_KEY_PREFIX = "doc:vector:";
    private static final String DOCUMENT_KEY_PREFIX = "doc:metadata:";
    private static final String ALL_DOCUMENTS_KEY = "doc:all:ids";

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    /**
     * 存储向量
     */
    public void storeVector(DocumentVector vector) {
        String key = VECTOR_KEY_PREFIX + vector.getId();
        Map<String, Object> hash = new HashMap<>();
        hash.put("id", vector.getId());
        hash.put("documentId", vector.getDocumentId());
        hash.put("fileName", vector.getFileName());
        hash.put("fileType", vector.getFileType());
        hash.put("content", vector.getContent());
        hash.put("chunkIndex", vector.getChunkIndex());
        hash.put("vector", JSON.toJSONString(vector.getVector()));
        hash.put("createdAt", vector.getCreatedAt().toString());

        redisTemplate.opsForHash().putAll(key, hash);
        redisTemplate.expire(key, 30, TimeUnit.DAYS);

        // 将向量ID添加到文档的向量列表
        String docVectorsKey = VECTOR_KEY_PREFIX + vector.getDocumentId() + ":vectors";
        redisTemplate.opsForSet().add(docVectorsKey, vector.getId());
        redisTemplate.expire(docVectorsKey, 30, TimeUnit.DAYS);
    }

    /**
     * 存储文档元数据
     */
    public void storeDocumentMeta(String documentId, Map<String, Object> meta) {
        String key = DOCUMENT_KEY_PREFIX + documentId;
        redisTemplate.opsForHash().putAll(key, meta);
        redisTemplate.expire(key, 30, TimeUnit.DAYS);

        // 将文档ID添加到全局集合
        redisTemplate.opsForSet().add(ALL_DOCUMENTS_KEY, documentId);
        redisTemplate.expire(ALL_DOCUMENTS_KEY, 30, TimeUnit.DAYS);
    }

    /**
     * 根据ID获取向量
     */
    public DocumentVector getVector(String id) {
        String key = VECTOR_KEY_PREFIX + id;
        Map<Object, Object> hash = redisTemplate.opsForHash().entries(key);
        if (hash.isEmpty()) {
            return null;
        }

        DocumentVector vector = new DocumentVector();
        vector.setId((String) hash.get("id"));
        vector.setDocumentId((String) hash.get("documentId"));
        vector.setFileName((String) hash.get("fileName"));
        vector.setFileType((String) hash.get("fileType"));
        vector.setContent((String) hash.get("content"));
        vector.setChunkIndex((String) hash.get("chunkIndex"));
        String vectorStr = (String) hash.get("vector");
        if (vectorStr != null) {
            vector.setVector(JSON.parseObject(vectorStr, Double[].class));
        }

        return vector;
    }

    /**
     * 获取文档的所有向量
     */
    public List<DocumentVector> getDocumentVectors(String documentId) {
        List<DocumentVector> vectors = new ArrayList<>();
        String docVectorsKey = VECTOR_KEY_PREFIX + documentId + ":vectors";
        Set<Object> vectorIds = redisTemplate.opsForSet().members(docVectorsKey);

        if (vectorIds != null) {
            for (Object idObj : vectorIds) {
                String id = String.valueOf(idObj);
                DocumentVector vector = getVector(id);
                if (vector != null) {
                    vectors.add(vector);
                }
            }
        }

        // 按 chunkIndex 排序
        vectors.sort(Comparator.comparing(DocumentVector::getChunkIndex));
        return vectors;
    }

    /**
     * 删除文档的所有向量
     */
    public void deleteDocumentVectors(String documentId) {
        // 获取并删除所有向量
        String docVectorsKey = VECTOR_KEY_PREFIX + documentId + ":vectors";
        Set<Object> vectorIds = redisTemplate.opsForSet().members(docVectorsKey);

        if (vectorIds != null) {
            for (Object idObj : vectorIds) {
                String key = VECTOR_KEY_PREFIX + idObj;
                redisTemplate.delete(key);
            }
        }

        // 删除向量ID集合
        redisTemplate.delete(docVectorsKey);

        // 删除元数据
        String metaKey = DOCUMENT_KEY_PREFIX + documentId;
        redisTemplate.delete(metaKey);

        // 从全局集合中移除文档ID
        redisTemplate.opsForSet().remove(ALL_DOCUMENTS_KEY, documentId);
    }

    /**
     * 获取所有文档ID列表
     */
    public Set<String> getAllDocumentIds() {
        Set<Object> ids = redisTemplate.opsForSet().members(ALL_DOCUMENTS_KEY);
        Set<String> result = new HashSet<>();
        if (ids != null) {
            for (Object id : ids) {
                result.add(String.valueOf(id));
            }
        }
        return result;
    }

    /**
     * 获取文档元数据
     */
    public Map<String, Object> getDocumentMeta(String documentId) {
        String key = DOCUMENT_KEY_PREFIX + documentId;
        Map<Object, Object> hash = redisTemplate.opsForHash().entries(key);

        Map<String, Object> result = new HashMap<>();
        for (Map.Entry<Object, Object> entry : hash.entrySet()) {
            result.put(String.valueOf(entry.getKey()), entry.getValue());
        }
        return result;
    }

    /**
     * 获取所有文档的简要信息
     */
    public List<Map<String, Object>> getAllDocumentsInfo() {
        List<Map<String, Object>> documents = new ArrayList<>();
        Set<String> documentIds = getAllDocumentIds();

        for (String docId : documentIds) {
            Map<String, Object> meta = getDocumentMeta(docId);
            if (!meta.isEmpty()) {
                documents.add(meta);
            }
        }

        return documents;
    }

    /**
     * 获取向量总数
     */
    public long getTotalVectorCount() {
        String pattern = VECTOR_KEY_PREFIX + "*";
        Set<String> keys = redisTemplate.keys(pattern);
        return keys != null ? keys.size() : 0;
    }

    /**
     * 搜索相似向量（暴力搜索）
     */
    public List<DocumentVector> searchSimilarVectors(Double[] queryVector, int topK) {
        List<DocumentVector> allVectors = getAllVectors();
        List<VectorScore> scores = new ArrayList<>();

        for (DocumentVector vector : allVectors) {
            double similarity = cosineSimilarity(queryVector, vector.getVector());
            scores.add(new VectorScore(vector, similarity));
        }

        // 排序并取 topK，同时把分数写入 DocumentVector
        return scores.stream()
                .sorted((a, b) -> Double.compare(b.score, a.score))
                .limit(topK)
                .peek(vs -> vs.vector.setScore(vs.score))
                .map(vs -> vs.vector)
                .collect(Collectors.toList());
    }

    /**
     * 获取所有向量（性能较差，仅用于小数据量）
     */
    private List<DocumentVector> getAllVectors() {
        List<DocumentVector> vectors = new ArrayList<>();
        String pattern = VECTOR_KEY_PREFIX + "*";
        Set<String> keys = redisTemplate.keys(pattern);

        if (keys != null) {
            for (String key : keys) {
                // 跳过文档向量列表的键
                if (key.contains(":vectors") || key.startsWith(DOCUMENT_KEY_PREFIX)) {
                    continue;
                }
                String id = key.replace(VECTOR_KEY_PREFIX, "");
                DocumentVector vector = getVector(id);
                if (vector != null) {
                    vectors.add(vector);
                }
            }
        }

        return vectors;
    }

    /**
     * 计算余弦相似度
     */
    private double cosineSimilarity(Double[] v1, Double[] v2) {
        if (v1 == null || v2 == null || v1.length != v2.length) {
            return 0;
        }

        double dotProduct = 0.0;
        double norm1 = 0.0;
        double norm2 = 0.0;

        for (int i = 0; i < v1.length; i++) {
            double val1 = v1[i] != null ? v1[i] : 0;
            double val2 = v2[i] != null ? v2[i] : 0;
            dotProduct += val1 * val2;
            norm1 += val1 * val1;
            norm2 += val2 * val2;
        }

        if (norm1 == 0 || norm2 == 0) {
            return 0;
        }

        return dotProduct / (Math.sqrt(norm1) * Math.sqrt(norm2));
    }

    /**
     * 向量分数内部类
     */
    private static class VectorScore {
        DocumentVector vector;
        double score;

        VectorScore(DocumentVector vector, double score) {
            this.vector = vector;
            this.score = score;
        }
    }
}