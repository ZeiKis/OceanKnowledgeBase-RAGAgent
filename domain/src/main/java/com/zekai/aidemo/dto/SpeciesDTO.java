package com.zekai.aidemo.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class SpeciesDTO {
    private Long id;
    private String name;
    private String scientificName;
    private Long categoryId;
    private String categoryName;
    private String habitat;
    private String diet;
    private String features;
    private String conservationStatus;
    private String imageUrl;
    private BigDecimal rating;
}