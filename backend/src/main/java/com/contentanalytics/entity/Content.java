package com.contentanalytics.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "content")
public class Content {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private String platform;

    @Column(nullable = false)
    private String category;

    @Column(nullable = false)
    private String author;

    private String description;

    private LocalDateTime publishedAt;

    private LocalDateTime createdAt = LocalDateTime.now();
}
