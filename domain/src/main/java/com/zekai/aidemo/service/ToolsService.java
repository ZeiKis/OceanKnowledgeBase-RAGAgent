package com.zekai.aidemo.service;

import com.zekai.aidemo.entity.DocumentVector;
import com.zekai.aidemo.service.VectorEmbeddingService;
import dev.langchain4j.agent.tool.P;
import dev.langchain4j.agent.tool.Tool;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Slf4j
@Service //加上这个注解 才会被注入到Spring容器中
public class ToolsService {

    @Autowired
    private VectorEmbeddingService vectorEmbeddingService;

    /**
     * 搜索海洋生物知识库
     */
    @Tool("搜索海洋生物知识库，获取相关信息")
    public String searchKnowledge(String query) {
        try {
            // 搜索相似内容
            List<DocumentVector> results = vectorEmbeddingService.searchSimilar(query, 5);

            if (results.isEmpty()) {
                return "未找到相关信息";
            }

            StringBuilder sb = new StringBuilder();
            sb.append("找到以下相关信息：\n\n");
            for (int i = 0; i < results.size(); i++) {
                DocumentVector v = results.get(i);
                sb.append(i + 1).append(". 【").append(v.getFileName()).append("】\n");
                sb.append(v.getContent()).append("\n\n");
            }
            return sb.toString();

        } catch (Exception e) {
            return "搜索失败：" + e.getMessage();
        }		
    }

    //@Tool这个注解 就是用来设置触发 让ai调用我们这个业务方法的关键词
    @Tool("根据海洋生物的名称查询详细信息")
    public String searchMessage(@P("海洋生物的名称，例如：小丑鱼、蓝鲸、海豚") String name) {
        log.info("AI捕获到的关键词: " + name);
        
        try {
            // 1. 调用向量搜索服务，查找最相关的3个片段
            // topK 设为 3，表示返回相似度最高的3个文本块
            java.util.List<DocumentVector> results = vectorEmbeddingService.searchSimilar(name, 3);

            if (results == null || results.isEmpty()) {
                return "在本地知识库中未找到关于 [" + name + "] 的相关信息。";
            }

            // 2. 将搜索结果拼接成字符串返回给 AI
            StringBuilder sb = new StringBuilder();
            sb.append("根据本地知识库检索到以下关于 [").append(name).append("] 的信息：\n\n");
            
            for (int i = 0; i < results.size(); i++) {
                DocumentVector vector = results.get(i);
                sb.append("【相关片段 ").append(i + 1).append("】（来源：").append(vector.getFileName()).append("）\n");
                sb.append(vector.getContent()).append("\n\n");
            }

            log.info("成功从本地知识库检索到 " + results.size() + "条相关信息");
            return sb.toString();

        } catch (Exception e) {
            log.error("检索本地知识库失败: " + e.getMessage());
            return "检索本地知识库时发生错误，请稍后重试。";
        }
    }
}
