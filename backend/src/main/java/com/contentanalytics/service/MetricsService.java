package com.contentanalytics.service;

import com.contentanalytics.dto.MetricsIngestRequest;
import com.contentanalytics.entity.Content;
import com.contentanalytics.entity.ContentMetrics;
import com.contentanalytics.repository.ContentMetricsRepository;
import com.contentanalytics.repository.ContentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class MetricsService {

    @Autowired
    private ContentMetricsRepository metricsRepository;

    @Autowired
    private ContentRepository contentRepository;

    public ContentMetrics ingestMetrics(MetricsIngestRequest request) {
        Content content = contentRepository.findById(request.getContentId())
                .orElseThrow(() -> new RuntimeException("Content not found"));
        ContentMetrics metrics = new ContentMetrics();
        metrics.setContent(content);
        metrics.setDate(request.getDate());
        metrics.setViews(request.getViews());
        metrics.setLikes(request.getLikes());
        metrics.setShares(request.getShares());
        metrics.setComments(request.getComments());
        metrics.setWatchTime(request.getWatchTime());
        metrics.setBounceRate(request.getBounceRate());
        return metricsRepository.save(metrics);
    }

    public List<ContentMetrics> getMetricsByContent(Long contentId) {
        return metricsRepository.findByContentId(contentId);
    }

    public List<ContentMetrics> getAllMetrics() {
        return metricsRepository.findAll();
    }
}
