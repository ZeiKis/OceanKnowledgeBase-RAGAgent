package com.zekai.aidemo.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zekai.aidemo.entity.KnowledgeDocument;
import org.apache.ibatis.annotations.*;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface KnowledgeDocumentMapper extends BaseMapper<KnowledgeDocument> {

    /**
     * 自定义更新方法
     */
    @Update("UPDATE knowledge_document SET chunk_count = #{chunkCount}, status = #{status}, updated_at = #{updatedAt} WHERE id = #{id}")
    int updateDocumentStatus(@Param("id") Long id, @Param("chunkCount") Integer chunkCount,
                             @Param("status") Integer status, @Param("updatedAt") LocalDateTime updatedAt);

    /**
     * 插入文档（返回自增ID）
     */
    @Insert("INSERT INTO knowledge_document (file_name, file_type, file_size, status, created_at) " +
            "VALUES (#{fileName}, #{fileType}, #{fileSize}, #{status}, #{createdAt})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insertDocument(KnowledgeDocument document);

    /**
     * 查询所有文档
     */
    @Select("SELECT * FROM knowledge_document ORDER BY created_at DESC")
    List<KnowledgeDocument> selectAllDocuments();
}