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
import org.springframework.data.elasticsearch.core.query.HighlightQuery;
import org.springframework.data.elasticsearch.core.query.highlight.Highlight;
import org.springframework.data.elasticsearch.core.query.highlight.HighlightField;
import org.springframework.data.elasticsearch.core.query.highlight.HighlightParameters;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.LinkedHashSet;
import java.util.Collections;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class SearchServiceImpl implements SearchService {

    @Autowired
    private ElasticsearchOperations elasticsearchOperations;

    @Autowired
    private SearchStatsService searchStatsService;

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

        // Build Highlight Parameters with HTML encoding for XSS safety
        HighlightParameters parameters = new HighlightParameters.HighlightParametersBuilder()
                .withPreTags("<em>")
                .withPostTags("</em>")
                .withEncoder("html")
                .build();

        Highlight highlight = new Highlight(
                parameters,
                List.of(new HighlightField("title"), new HighlightField("preview"))
        );

        query.setHighlightQuery(new HighlightQuery(highlight, ContentDocument.class));

        // 3. Search and Map to Page
        SearchHits<ContentDocument> searchHits = elasticsearchOperations.search(query, ContentDocument.class);
        List<ContentDocument> content = searchHits.stream()
                .map(hit -> {
                    ContentDocument doc = hit.getContent();
                    Map<String, List<String>> highlightFields = hit.getHighlightFields();
                    if (highlightFields.containsKey("title")) {
                        doc.setTitle(String.join("...", highlightFields.get("title")));
                    }
                    if (highlightFields.containsKey("preview")) {
                        doc.setPreview(String.join("...", highlightFields.get("preview")));
                    }
                    return doc;
                })
                .collect(Collectors.toList());

        return new PageImpl<>(content, pageable, searchHits.getTotalHits());
    }

    @Override
    public List<String> getSuggestions(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return Collections.emptyList();
        }

        String trimmed = keyword.trim().toLowerCase();
        Set<String> suggestionsSet = new LinkedHashSet<>();

        // 1. 优先从 Redis 热门搜索词中匹配前缀
        try {
            List<Map<String, Object>> hotWords = searchStatsService.getHotSearchWords(100);
            if (hotWords != null) {
                for (Map<String, Object> item : hotWords) {
                    if (item.get("word") == null) continue;
                    String word = item.get("word").toString();
                    if (word.toLowerCase().startsWith(trimmed)) {
                        suggestionsSet.add(word);
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("[Search Debug] Failed to get suggestions from Redis hot words: " + e.getMessage());
        }

        // 2. 使用 ES 进行 match_phrase_prefix 匹配已发布的文章标题做补充
        try {
            String status = "已发布";
            String escapeKeyword = escapeJson(trimmed);
            String jsonQuery = "{\"bool\": {\"must\": [" +
                    "{\"term\": {\"status\": \"" + escapeJson(status) + "\"}}," +
                    "{\"match_phrase_prefix\": {\"title\": \"" + escapeKeyword + "\"}}" +
                    "]}}";

            StringQuery query = new StringQuery(jsonQuery);
            query.setPageable(PageRequest.of(0, 10));

            SearchHits<ContentDocument> searchHits = elasticsearchOperations.search(query, ContentDocument.class);
            if (searchHits != null) {
                searchHits.stream()
                        .map(hit -> hit.getContent().getTitle())
                        .filter(Objects::nonNull)
                        .forEach(title -> {
                            String shortTitle = title;
                            if (shortTitle.length() > 25) {
                                shortTitle = shortTitle.substring(0, 25);
                            }
                            suggestionsSet.add(shortTitle);
                        });
            }
        } catch (Exception e) {
            System.err.println("[Search Debug] Failed to get suggestions from Elasticsearch: " + e.getMessage());
        }

        // 3. 限制返回前 10 条
        return suggestionsSet.stream()
                .limit(10)
                .collect(Collectors.toList());
    }
}
