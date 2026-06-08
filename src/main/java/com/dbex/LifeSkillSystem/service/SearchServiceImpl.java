package com.dbex.LifeSkillSystem.service;

import com.dbex.LifeSkillSystem.entity.ContentDocument;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.data.elasticsearch.core.SearchHit;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.data.elasticsearch.core.query.StringQuery;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class SearchServiceImpl implements SearchService {

    @Autowired
    private ElasticsearchOperations elasticsearchOperations;

    private String escapeJson(String input) {
        if (input == null) return "";
        return input.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    @Override
    public Page<ContentDocument> searchContent(String keyword, String category, String sortBy, int page, int size) {
        // 1. Build Pageable with Sort
        Sort sort = Sort.unsorted();
        if ("newest".equalsIgnoreCase(sortBy)) {
            sort = Sort.by(Sort.Direction.DESC, "reviewTime");
        } else if ("popular".equalsIgnoreCase(sortBy) || "likes".equalsIgnoreCase(sortBy)) {
            sort = Sort.by(Sort.Direction.DESC, "views");
        }
        
        Pageable pageable = PageRequest.of(page - 1, size, sort);

        // 2. Build JSON Query String
        String status = "\u5df2\u53d1\u5e03"; // "已发布"
        boolean hasKeyword = keyword != null && !keyword.trim().isEmpty();
        boolean hasCategory = category != null && !category.trim().isEmpty() && !"\u5168\u90e8".equals(category.trim()); // "全部"

        StringBuilder queryBuilder = new StringBuilder();
        queryBuilder.append("{\"bool\": {\"must\": [");
        queryBuilder.append("{\"term\": {\"status\": \"").append(escapeJson(status)).append("\"}}");

        if (hasCategory) {
            queryBuilder.append(", {\"term\": {\"category\": \"").append(escapeJson(category.trim())).append("\"}}");
        }

        if (hasKeyword) {
            queryBuilder.append(", {\"multi_match\": {");
            queryBuilder.append("\"query\": \"").append(escapeJson(keyword.trim())).append("\", ");
            queryBuilder.append("\"fields\": [\"title^2\", \"preview\"]");
            queryBuilder.append("}}");
        }

        queryBuilder.append("]}}");

        String jsonQuery = queryBuilder.toString();
        System.out.println("[Search Debug] Executing StringQuery: " + jsonQuery);

        StringQuery query = new StringQuery(jsonQuery);
        query.setPageable(pageable);

        // 3. Search and Map to Page
        SearchHits<ContentDocument> searchHits = elasticsearchOperations.search(query, ContentDocument.class);
        List<ContentDocument> content = searchHits.stream()
                .map(SearchHit::getContent)
                .collect(Collectors.toList());

        return new PageImpl<>(content, pageable, searchHits.getTotalHits());
    }
}
