package com.contentanalytics.dto;

import lombok.Data;
import java.util.List;
import java.util.Map;

@Data
public class ReportResponse {
    private Map<String, Object> summary;
    private List<Map<String, Object>> topPerformers;
    private List<Map<String, Object>> bottomPerformers;
    private List<Map<String, Object>> trendData;
    private List<Map<String, Object>> rankingData;
}
