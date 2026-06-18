package com.contentanalytics.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "content_metrics")
public class ContentMetrics {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "content_id", nullable = false)
    private Content content;

    @Column(nullable = false)
    private LocalDate date;

    private Long views = 0L;
    private Long likes = 0L;
    private Long shares = 0L;
    private Long comments = 0L;
    private Double watchTime = 0.0;
    private Double bounceRate = 0.0;

    private LocalDateTime createdAt = LocalDateTime.now();
}
