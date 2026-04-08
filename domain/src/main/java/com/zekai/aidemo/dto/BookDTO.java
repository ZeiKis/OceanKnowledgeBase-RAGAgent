package com.zekai.aidemo.dto;

import lombok.Data;

@Data
public class BookDTO {
    private Long id;
    private String title;
    private String author;
    private String coverEmoji;
    private Integer pages;
    private String description;
    private String content;
    private Integer views;
}