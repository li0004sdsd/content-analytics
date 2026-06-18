package com.contentanalytics.controller;

import com.contentanalytics.dto.AnalyticsResponse;
import com.contentanalytics.service.AnalyticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/analytics")
public class AnalyticsController {

    @Autowired
    private AnalyticsService analyticsService;

    @GetMapping("/platform/{platform}")
    public ResponseEntity<AnalyticsResponse> analyzeByPlatform(@PathVariable String platform) {
        return ResponseEntity.ok(analyticsService.analyzeByPlatform(platform));
    }

    @GetMapping("/category/{category}")
    public ResponseEntity<AnalyticsResponse> analyzeByCategory(@PathVariable String category) {
        return ResponseEntity.ok(analyticsService.analyzeByCategory(category));
    }

    @GetMapping("/author/{author}")
    public ResponseEntity<AnalyticsResponse> analyzeByAuthor(@PathVariable String author) {
        return ResponseEntity.ok(analyticsService.analyzeByAuthor(author));
    }

    @GetMapping("/period")
    public ResponseEntity<AnalyticsResponse> analyzeByPeriod(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return ResponseEntity.ok(analyticsService.analyzeByTimePeriod(startDate, endDate));
    }

    @GetMapping("/platforms")
    public ResponseEntity<List<Map<String, Object>>> getAllPlatformAnalytics() {
        return ResponseEntity.ok(analyticsService.getAllPlatformAnalytics());
    }

    @GetMapping("/categories")
    public ResponseEntity<List<Map<String, Object>>> getAllCategoryAnalytics() {
        return ResponseEntity.ok(analyticsService.getAllCategoryAnalytics());
    }
}
