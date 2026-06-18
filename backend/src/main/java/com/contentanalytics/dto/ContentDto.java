package com.contentanalytics.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ContentDto {
    private Long id;
    @NotBlank
    private String title;
    @NotBlank
    private String platform;
    @NotBlank
    private String category;
    @NotBlank
    private String author;
    private String description;
    private LocalDateTime publishedAt;
}
