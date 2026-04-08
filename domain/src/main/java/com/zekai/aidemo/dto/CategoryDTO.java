package com.zekai.aidemo.dto;

import lombok.Data;
import java.util.List;

@Data
public class CategoryDTO {
    private Long id;
    private String name;
    private String emoji;
    private Long parentId;
    private String description;
    private Integer sortOrder;
    private List<CategoryDTO> children;
    private Integer speciesCount;
}