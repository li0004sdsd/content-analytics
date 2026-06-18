package com.contentanalytics.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.LocalDate;

@Data
public class MetricsIngestRequest {
    @NotNull
    private Long contentId;
    @NotNull
    private LocalDate date;
    private Long views = 0L;
    private Long likes = 0L;
    private Long shares = 0L;
    private Long comments = 0L;
    private Double watchTime = 0.0;
    private Double bounceRate = 0.0;
}
