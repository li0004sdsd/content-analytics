package com.contentanalytics.service;

import com.contentanalytics.dto.ReportResponse;
import com.contentanalytics.entity.Content;
import com.contentanalytics.entity.ContentMetrics;
import com.contentanalytics.repository.ContentMetricsRepository;
import com.contentanalytics.repository.ContentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ReportService {

    @Autowired
    private ContentRepository contentRepository;

    @Autowired
    private ContentMetricsRepository metricsRepository;

    public ReportResponse generateReport() {
        ReportResponse report = new ReportResponse();
        List<ContentMetrics> allMetrics = metricsRepository.findAll();
        List<Content> allContent = contentRepository.findAll();

        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("totalContent", allContent.size());
        summary.put("totalViews", allMetrics.stream().mapToLong(ContentMetrics::getViews).sum());
        summary.put("totalLikes", allMetrics.stream().mapToLong(ContentMetrics::getLikes).sum());
        summary.put("totalShares", allMetrics.stream().mapToLong(ContentMetrics::getShares).sum());
        summary.put("totalComments", allMetrics.stream().mapToLong(ContentMetrics::getComments).sum());
        summary.put("avgBounceRate", allMetrics.stream().mapToDouble(ContentMetrics::getBounceRate).average().orElse(0.0));
        summary.put("avgWatchTime", allMetrics.stream().mapToDouble(ContentMetrics::getWatchTime).average().orElse(0.0));
        report.setSummary(summary);

        Map<Long, Double> contentScores = new HashMap<>();
        for (Content c : allContent) {
            List<ContentMetrics> cMetrics = metricsRepository.findByContentId(c.getId());
            double score = calculateCompositeScore(cMetrics);
            contentScores.put(c.getId(), score);
        }

        List<Map<String, Object>> ranking = allContent.stream()
                .map(c -> {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("id", c.getId());
                    m.put("title", c.getTitle());
                    m.put("platform", c.getPlatform());
                    m.put("category", c.getCategory());
                    m.put("author", c.getAuthor());
                    m.put("compositeScore", contentScores.getOrDefault(c.getId(), 0.0));
                    List<ContentMetrics> cMetrics = metricsRepository.findByContentId(c.getId());
                    m.put("totalViews", cMetrics.stream().mapToLong(ContentMetrics::getViews).sum());
                    m.put("totalLikes", cMetrics.stream().mapToLong(ContentMetrics::getLikes).sum());
                    m.put("totalShares", cMetrics.stream().mapToLong(ContentMetrics::getShares).sum());
                    m.put("totalComments", cMetrics.stream().mapToLong(ContentMetrics::getComments).sum());
                    m.put("avgBounceRate", cMetrics.stream().mapToDouble(ContentMetrics::getBounceRate).average().orElse(0.0));
                    return m;
                })
                .sorted((a, b) -> Double.compare((Double)b.get("compositeScore"), (Double)a.get("compositeScore")))
                .collect(Collectors.toList());
        report.setRankingData(ranking);

        List<Map<String, Object>> top = ranking.stream().limit(5).collect(Collectors.toList());
        report.setTopPerformers(top);

        List<Map<String, Object>> bottom = new ArrayList<>(ranking);
        Collections.reverse(bottom);
        report.setBottomPerformers(bottom.stream().limit(5).collect(Collectors.toList()));

        Map<String, List<ContentMetrics>> byCategoryMap = allMetrics.stream()
                .collect(Collectors.groupingBy(m -> m.getContent().getCategory()));
        Map<String, Double> categoryAvgScore = new HashMap<>();
        for (Map.Entry<String, List<ContentMetrics>> entry : byCategoryMap.entrySet()) {
            categoryAvgScore.put(entry.getKey(), calculateCompositeScore(entry.getValue()));
        }

        List<Map<String, Object>> trend = allMetrics.stream()
                .sorted(Comparator.comparing(ContentMetrics::getDate))
                .map(m -> {
                    Map<String, Object> point = new LinkedHashMap<>();
                    point.put("date", m.getDate().toString());
                    point.put("views", m.getViews());
                    point.put("likes", m.getLikes());
                    point.put("shares", m.getShares());
                    point.put("comments", m.getComments());
                    return point;
                }).collect(Collectors.toList());
        report.setTrendData(trend);

        return report;
    }

    public List<Map<String, Object>> getRanking() {
        ReportResponse report = generateReport();
        return report.getRankingData();
    }

    public Map<String, Object> getBenchmarking(Long contentId) {
        Content content = contentRepository.findById(contentId)
                .orElseThrow(() -> new RuntimeException("Content not found"));
        List<ContentMetrics> contentMetrics = metricsRepository.findByContentId(contentId);
        List<ContentMetrics> categoryMetrics = metricsRepository.findByCategory(content.getCategory());

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("contentId", contentId);
        result.put("contentTitle", content.getTitle());
        result.put("category", content.getCategory());

        double contentScore = calculateCompositeScore(contentMetrics);
        double categoryAvgScore = calculateCompositeScore(categoryMetrics) /
                Math.max(1, categoryMetrics.stream()
                        .collect(Collectors.groupingBy(m -> m.getContent().getId())).size());

        result.put("compositeScore", contentScore);
        result.put("categoryAverageScore", categoryAvgScore);
        result.put("percentageVsCategory", categoryAvgScore > 0 ? (contentScore - categoryAvgScore) / categoryAvgScore * 100 : 0.0);

        Map<String, Object> contentStats = new LinkedHashMap<>();
        contentStats.put("totalViews", contentMetrics.stream().mapToLong(ContentMetrics::getViews).sum());
        contentStats.put("totalLikes", contentMetrics.stream().mapToLong(ContentMetrics::getLikes).sum());
        contentStats.put("totalShares", contentMetrics.stream().mapToLong(ContentMetrics::getShares).sum());
        contentStats.put("totalComments", contentMetrics.stream().mapToLong(ContentMetrics::getComments).sum());
        contentStats.put("avgBounceRate", contentMetrics.stream().mapToDouble(ContentMetrics::getBounceRate).average().orElse(0.0));
        result.put("contentStats", contentStats);

        Map<String, Object> categoryStats = new LinkedHashMap<>();
        categoryStats.put("avgViews", categoryMetrics.stream().mapToLong(ContentMetrics::getViews).average().orElse(0.0));
        categoryStats.put("avgLikes", categoryMetrics.stream().mapToLong(ContentMetrics::getLikes).average().orElse(0.0));
        categoryStats.put("avgShares", categoryMetrics.stream().mapToLong(ContentMetrics::getShares).average().orElse(0.0));
        categoryStats.put("avgComments", categoryMetrics.stream().mapToLong(ContentMetrics::getComments).average().orElse(0.0));
        categoryStats.put("avgBounceRate", categoryMetrics.stream().mapToDouble(ContentMetrics::getBounceRate).average().orElse(0.0));
        result.put("categoryStats", categoryStats);

        return result;
    }

    private double calculateCompositeScore(List<ContentMetrics> metrics) {
        if (metrics.isEmpty()) return 0.0;
        long totalViews = metrics.stream().mapToLong(ContentMetrics::getViews).sum();
        long totalLikes = metrics.stream().mapToLong(ContentMetrics::getLikes).sum();
        long totalShares = metrics.stream().mapToLong(ContentMetrics::getShares).sum();
        long totalComments = metrics.stream().mapToLong(ContentMetrics::getComments).sum();
        double avgBounceRate = metrics.stream().mapToDouble(ContentMetrics::getBounceRate).average().orElse(0.0);
        double avgWatchTime = metrics.stream().mapToDouble(ContentMetrics::getWatchTime).average().orElse(0.0);
        return totalViews * 0.3 + (totalLikes + totalShares * 2 + totalComments) * 0.4 +
               avgWatchTime * 0.2 + (100 - avgBounceRate) * 0.1;
    }
}
