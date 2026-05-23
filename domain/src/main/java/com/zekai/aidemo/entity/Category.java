package com.zekai.aidemo.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
@TableName("marine_category")
public class Category {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String name;
    
    private String emoji;
    
    private Long parentId;
    
    private String description;

    // 排序
    private Integer sortOrder;
    
    private Integer status;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
    
    // 非数据库字段，用于前端树形结构
    @TableField(exist = false)
    private List<Category> children;
    
    // 非数据库字段，物种数量
    @TableField(exist = false)
    private Integer speciesCount;
}