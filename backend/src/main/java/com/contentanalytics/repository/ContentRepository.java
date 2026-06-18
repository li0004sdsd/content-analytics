package com.contentanalytics.repository;

import com.contentanalytics.entity.Content;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface ContentRepository extends JpaRepository<Content, Long> {
    List<Content> findByPlatform(String platform);
    List<Content> findByCategory(String category);
    List<Content> findByAuthor(String author);

    @Query("SELECT DISTINCT c.platform FROM Content c")
    List<String> findDistinctPlatforms();

    @Query("SELECT DISTINCT c.category FROM Content c")
    List<String> findDistinctCategories();

    @Query("SELECT DISTINCT c.author FROM Content c")
    List<String> findDistinctAuthors();
}
