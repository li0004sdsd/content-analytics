package com.contentanalytics.service;

import com.contentanalytics.dto.ContentDto;
import com.contentanalytics.entity.Content;
import com.contentanalytics.repository.ContentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class ContentService {

    @Autowired
    private ContentRepository contentRepository;

    public Content createContent(ContentDto dto) {
        Content content = new Content();
        content.setTitle(dto.getTitle());
        content.setPlatform(dto.getPlatform());
        content.setCategory(dto.getCategory());
        content.setAuthor(dto.getAuthor());
        content.setDescription(dto.getDescription());
        content.setPublishedAt(dto.getPublishedAt());
        return contentRepository.save(content);
    }

    public List<Content> getAllContent() {
        return contentRepository.findAll();
    }

    public Content getContentById(Long id) {
        return contentRepository.findById(id).orElseThrow(() -> new RuntimeException("Content not found"));
    }

    public Content updateContent(Long id, ContentDto dto) {
        Content content = getContentById(id);
        content.setTitle(dto.getTitle());
        content.setPlatform(dto.getPlatform());
        content.setCategory(dto.getCategory());
        content.setAuthor(dto.getAuthor());
        content.setDescription(dto.getDescription());
        content.setPublishedAt(dto.getPublishedAt());
        return contentRepository.save(content);
    }

    public void deleteContent(Long id) {
        contentRepository.deleteById(id);
    }

    public List<String> getPlatforms() {
        return contentRepository.findDistinctPlatforms();
    }

    public List<String> getCategories() {
        return contentRepository.findDistinctCategories();
    }

    public List<String> getAuthors() {
        return contentRepository.findDistinctAuthors();
    }
}
