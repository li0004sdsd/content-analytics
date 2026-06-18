package com.contentanalytics.repository;

import com.contentanalytics.entity.ContentMetrics;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.util.List;

public interface ContentMetricsRepository extends JpaRepository<ContentMetrics, Long> {
    List<ContentMetrics> findByContentId(Long contentId);

    List<ContentMetrics> findByDateBetween(LocalDate startDate, LocalDate endDate);

    @Query("SELECT m FROM ContentMetrics m WHERE m.content.id = :contentId AND m.date BETWEEN :start AND :end")
    List<ContentMetrics> findByContentIdAndDateRange(@Param("contentId") Long contentId,
                                                      @Param("start") LocalDate start,
                                                      @Param("end") LocalDate end);

    @Query("SELECT m FROM ContentMetrics m WHERE m.content.platform = :platform")
    List<ContentMetrics> findByPlatform(@Param("platform") String platform);

    @Query("SELECT m FROM ContentMetrics m WHERE m.content.category = :category")
    List<ContentMetrics> findByCategory(@Param("category") String category);

    @Query("SELECT m FROM ContentMetrics m WHERE m.content.author = :author")
    List<ContentMetrics> findByAuthor(@Param("author") String author);

    @Query("SELECT SUM(m.views) FROM ContentMetrics m WHERE m.content.id = :contentId")
    Long sumViewsByContentId(@Param("contentId") Long contentId);

    @Query("SELECT AVG(m.bounceRate) FROM ContentMetrics m WHERE m.content.category = :category")
    Double avgBounceRateByCategory(@Param("category") String category);
}
