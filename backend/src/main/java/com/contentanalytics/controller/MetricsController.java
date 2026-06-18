package com.contentanalytics.controller;

import com.contentanalytics.dto.MetricsIngestRequest;
import com.contentanalytics.entity.ContentMetrics;
import com.contentanalytics.service.MetricsService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/metrics")
public class MetricsController {

    @Autowired
    private MetricsService metricsService;

    @PostMapping("/ingest")
    public ResponseEntity<ContentMetrics> ingestMetrics(@Valid @RequestBody MetricsIngestRequest request) {
        return ResponseEntity.ok(metricsService.ingestMetrics(request));
    }

    @GetMapping("/content/{contentId}")
    public ResponseEntity<List<ContentMetrics>> getMetricsByContent(@PathVariable Long contentId) {
        return ResponseEntity.ok(metricsService.getMetricsByContent(contentId));
    }

    @GetMapping
    public ResponseEntity<List<ContentMetrics>> getAllMetrics() {
        return ResponseEntity.ok(metricsService.getAllMetrics());
    }
}
