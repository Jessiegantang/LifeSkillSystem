package com.dbex.LifeSkillSystem.service;

import com.dbex.LifeSkillSystem.entity.ContentDocument;
import org.springframework.data.domain.Page;

public interface SearchService {
    Page<ContentDocument> searchContent(String keyword, String category, String sortBy, int page, int size);
    java.util.List<String> getSuggestions(String keyword);
}
