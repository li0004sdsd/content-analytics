package com.contentanalytics.dto;

import lombok.Data;
import java.util.Map;
import java.util.List;

@Data
public class AnalyticsResponse {
    private String dimension;
    private String dimensionValue;
    private Long totalViews;
    private Long totalLikes;
    private Long totalShares;
    private Long totalComments;
    private Double avgWatchTime;
    private Double avgBounceRate;
    private Double engagementRate;
    private List<Map<String, Object>> timeSeries;
}
