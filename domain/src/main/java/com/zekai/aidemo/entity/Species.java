package com.zekai.aidemo.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 物种
 */
@Data
@TableName("marine_species")
public class Species {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String name;
    
    private String scientificName;
    
    private Long categoryId;
    
    private String habitat;
    
    private String diet;
    
    private String features;
    
    private String conservationStatus;
    
    private String imageUrl;
    
    private BigDecimal rating;
    
    private Integer status;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}