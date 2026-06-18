package com.contentanalytics.controller;

import com.contentanalytics.dto.ReportResponse;
import com.contentanalytics.service.ReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    @Autowired
    private ReportService reportService;

    @GetMapping
    public ResponseEntity<ReportResponse> generateReport() {
        return ResponseEntity.ok(reportService.generateReport());
    }

    @GetMapping("/ranking")
    public ResponseEntity<List<Map<String, Object>>> getRanking() {
        return ResponseEntity.ok(reportService.getRanking());
    }

    @GetMapping("/benchmark/{contentId}")
    public ResponseEntity<Map<String, Object>> getBenchmarking(@PathVariable Long contentId) {
        return ResponseEntity.ok(reportService.getBenchmarking(contentId));
    }
}
