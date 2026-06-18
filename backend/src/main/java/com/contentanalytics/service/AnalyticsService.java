package com.contentanalytics.service;

import com.contentanalytics.dto.AnalyticsResponse;
import com.contentanalytics.entity.ContentMetrics;
import com.contentanalytics.repository.ContentMetricsRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class AnalyticsService {

    @Autowired
    private ContentMetricsRepository metricsRepository;

    public AnalyticsResponse analyzeByPlatform(String platform) {
        List<ContentMetrics> metrics = metricsRepository.findByPlatform(platform);
        return buildAnalyticsResponse("platform", platform, metrics);
    }

    public AnalyticsResponse analyzeByCategory(String category) {
        List<ContentMetrics> metrics = metricsRepository.findByCategory(category);
        return buildAnalyticsResponse("category", category, metrics);
    }

    public AnalyticsResponse analyzeByAuthor(String author) {
        List<ContentMetrics> metrics = metricsRepository.findByAuthor(author);
        return buildAnalyticsResponse("author", author, metrics);
    }

    public AnalyticsResponse analyzeByTimePeriod(LocalDate startDate, LocalDate endDate) {
        List<ContentMetrics> metrics = metricsRepository.findByDateBetween(startDate, endDate);
        return buildAnalyticsResponse("period", startDate + " to " + endDate, metrics);
    }

    public List<Map<String, Object>> getAllPlatformAnalytics() {
        List<ContentMetrics> all = metricsRepository.findAll();
        Map<String, List<ContentMetrics>> byPlatform = all.stream()
                .collect(Collectors.groupingBy(m -> m.getContent().getPlatform()));
        List<Map<String, Object>> result = new ArrayList<>();
        for (Map.Entry<String, List<ContentMetrics>> entry : byPlatform.entrySet()) {
            Map<String, Object> item = buildSummaryMap(entry.getKey(), entry.getValue());
            result.add(item);
        }
        return result;
    }

    public List<Map<String, Object>> getAllCategoryAnalytics() {
        List<ContentMetrics> all = metricsRepository.findAll();
        Map<String, List<ContentMetrics>> byCategory = all.stream()
                .collect(Collectors.groupingBy(m -> m.getContent().getCategory()));
        List<Map<String, Object>> result = new ArrayList<>();
        for (Map.Entry<String, List<ContentMetrics>> entry : byCategory.entrySet()) {
            Map<String, Object> item = buildSummaryMap(entry.getKey(), entry.getValue());
            result.add(item);
        }
        return result;
    }

    private AnalyticsResponse buildAnalyticsResponse(String dimension, String value, List<ContentMetrics> metrics) {
        AnalyticsResponse response = new AnalyticsResponse();
        response.setDimension(dimension);
        response.setDimensionValue(value);
        if (metrics.isEmpty()) {
            response.setTotalViews(0L);
            response.setTotalLikes(0L);
            response.setTotalShares(0L);
            response.setTotalComments(0L);
            response.setAvgWatchTime(0.0);
            response.setAvgBounceRate(0.0);
            response.setEngagementRate(0.0);
            response.setTimeSeries(new ArrayList<>());
            return response;
        }
        long totalViews = metrics.stream().mapToLong(ContentMetrics::getViews).sum();
        long totalLikes = metrics.stream().mapToLong(ContentMetrics::getLikes).sum();
        long totalShares = metrics.stream().mapToLong(ContentMetrics::getShares).sum();
        long totalComments = metrics.stream().mapToLong(ContentMetrics::getComments).sum();
        double avgWatchTime = metrics.stream().mapToDouble(ContentMetrics::getWatchTime).average().orElse(0.0);
        double avgBounceRate = metrics.stream().mapToDouble(ContentMetrics::getBounceRate).average().orElse(0.0);
        double engagementRate = totalViews > 0 ? (double)(totalLikes + totalShares + totalComments) / totalViews * 100 : 0.0;

        response.setTotalViews(totalViews);
        response.setTotalLikes(totalLikes);
        response.setTotalShares(totalShares);
        response.setTotalComments(totalComments);
        response.setAvgWatchTime(avgWatchTime);
        response.setAvgBounceRate(avgBounceRate);
        response.setEngagementRate(engagementRate);

        List<Map<String, Object>> timeSeries = metrics.stream()
                .sorted(Comparator.comparing(ContentMetrics::getDate))
                .map(m -> {
                    Map<String, Object> point = new LinkedHashMap<>();
                    point.put("date", m.getDate().toString());
                    point.put("views", m.getViews());
                    point.put("likes", m.getLikes());
                    point.put("shares", m.getShares());
                    point.put("comments", m.getComments());
                    point.put("watchTime", m.getWatchTime());
                    point.put("bounceRate", m.getBounceRate());
                    return point;
                }).collect(Collectors.toList());
        response.setTimeSeries(timeSeries);
        return response;
    }

    private Map<String, Object> buildSummaryMap(String key, List<ContentMetrics> metrics) {
        Map<String, Object> item = new LinkedHashMap<>();
        item.put("name", key);
        item.put("totalViews", metrics.stream().mapToLong(ContentMetrics::getViews).sum());
        item.put("totalLikes", metrics.stream().mapToLong(ContentMetrics::getLikes).sum());
        item.put("totalShares", metrics.stream().mapToLong(ContentMetrics::getShares).sum());
        item.put("totalComments", metrics.stream().mapToLong(ContentMetrics::getComments).sum());
        double avgBounceRate = metrics.stream().mapToDouble(ContentMetrics::getBounceRate).average().orElse(0.0);
        item.put("avgBounceRate", avgBounceRate);
        long totalViews = (Long) item.get("totalViews");
        long totalEngagements = (Long)item.get("totalLikes") + (Long)item.get("totalShares") + (Long)item.get("totalComments");
        item.put("engagementRate", totalViews > 0 ? (double)totalEngagements / totalViews * 100 : 0.0);
        return item;
    }
}
