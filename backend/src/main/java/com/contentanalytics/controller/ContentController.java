package com.contentanalytics.controller;

import com.contentanalytics.dto.ContentDto;
import com.contentanalytics.entity.Content;
import com.contentanalytics.service.ContentService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/content")
public class ContentController {

    @Autowired
    private ContentService contentService;

    @PostMapping
    public ResponseEntity<Content> createContent(@Valid @RequestBody ContentDto dto) {
        return ResponseEntity.ok(contentService.createContent(dto));
    }

    @GetMapping
    public ResponseEntity<List<Content>> getAllContent() {
        return ResponseEntity.ok(contentService.getAllContent());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Content> getContent(@PathVariable Long id) {
        return ResponseEntity.ok(contentService.getContentById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Content> updateContent(@PathVariable Long id, @Valid @RequestBody ContentDto dto) {
        return ResponseEntity.ok(contentService.updateContent(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteContent(@PathVariable Long id) {
        contentService.deleteContent(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/platforms")
    public ResponseEntity<List<String>> getPlatforms() {
        return ResponseEntity.ok(contentService.getPlatforms());
    }

    @GetMapping("/categories")
    public ResponseEntity<List<String>> getCategories() {
        return ResponseEntity.ok(contentService.getCategories());
    }

    @GetMapping("/authors")
    public ResponseEntity<List<String>> getAuthors() {
        return ResponseEntity.ok(contentService.getAuthors());
    }
}
