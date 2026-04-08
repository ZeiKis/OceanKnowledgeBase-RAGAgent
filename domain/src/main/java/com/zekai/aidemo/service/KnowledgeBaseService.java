package com.zekai.aidemo.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zekai.aidemo.entity.DocumentVector;
import com.zekai.aidemo.entity.KnowledgeDocument;
import com.zekai.aidemo.mapper.KnowledgeDocumentMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class KnowledgeBaseService extends ServiceImpl<KnowledgeDocumentMapper, KnowledgeDocument> {

    @Autowired
    private DocumentParserService documentParserService;

    @Autowired
    private VectorEmbeddingService vectorEmbeddingService;

    @Autowired
    private KnowledgeDocumentMapper knowledgeDocumentMapper;

    /**
     * 上传并处理文档
     */
    @Transactional(rollbackFor = Exception.class)
    public KnowledgeDocument uploadDocument(MultipartFile file) throws Exception {
        // 1. 保存文档记录
        KnowledgeDocument document = new KnowledgeDocument();
        document.setFileName(file.getOriginalFilename());
        document.setFileType(getFileType(file.getOriginalFilename()));
        document.setFileSize(file.getSize());
        document.setStatus(0); // 处理中
        document.setCreatedAt(LocalDateTime.now());

        boolean saved = save(document);
        System.out.println("保存结果: " + saved);
        System.out.println("文档ID: " + document.getId());

        if (!saved || document.getId() == null) {
            throw new RuntimeException("保存文档记录失败");
        }

        try {
            // 2. 解析文档内容
            String content = documentParserService.parseDocument(file);
            System.out.println("解析内容长度: " + content.length());

            // 3. 生成向量并存储
            List<DocumentVector> vectors = vectorEmbeddingService.processDocument(
                    String.valueOf(document.getId()),
                    document.getFileName(),
                    document.getFileType(),
                    content
            );

            // 4. 使用自定义方法更新（绕过逻辑删除）
            int updated = knowledgeDocumentMapper.updateDocumentStatus(
                    document.getId(),
                    vectors.size(),
                    1,
                    LocalDateTime.now()
            );
            System.out.println("自定义更新结果: " + updated);

            if (updated > 0) {
                // 返回更新后的文档
                KnowledgeDocument result = getById(document.getId());
                System.out.println("最终文档状态: " + result.getStatus());
                return result;
            } else {
                throw new RuntimeException("更新文档状态失败");
            }

        } catch (Exception e) {
            // 处理失败
            System.err.println("处理失败: " + e.getMessage());
            e.printStackTrace();

            // 使用自定义更新设置失败状态
            knowledgeDocumentMapper.updateDocumentStatus(
                    document.getId(),
                    0,
                    2,
                    LocalDateTime.now()
            );

            throw e;
        }
    }

    /**
     * 获取所有文档（包括处理中和失败的）
     */
    public List<KnowledgeDocument> getAllDocuments() {
        LambdaQueryWrapper<KnowledgeDocument> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(KnowledgeDocument::getCreatedAt);
        List<KnowledgeDocument> list = list(wrapper);
        System.out.println("查询到 " + list.size() + " 条文档记录");
        return list;
    }

    /**
     * 获取已完成的文档
     */
    public List<KnowledgeDocument> getCompletedDocuments() {
        LambdaQueryWrapper<KnowledgeDocument> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(KnowledgeDocument::getStatus, 1)
                .orderByDesc(KnowledgeDocument::getCreatedAt);
        return list(wrapper);
    }

    /**
     * 删除文档
     */
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteDocument(Long id) {
        try {
            // 删除向量
            vectorEmbeddingService.deleteDocumentVectors(String.valueOf(id));
            // 删除记录
            return removeById(id);
        } catch (Exception e) {
            System.err.println("删除文档失败: " + e.getMessage());
            e.printStackTrace();
            return removeById(id);
        }
    }

    /**
     * 获取文件类型
     */
    private String getFileType(String fileName) {
        if (fileName == null) {
            return "";
        }
        int lastDot = fileName.lastIndexOf(".");
        if (lastDot == -1) {
            return "";
        }
        return fileName.substring(lastDot + 1).toLowerCase();
    }
}