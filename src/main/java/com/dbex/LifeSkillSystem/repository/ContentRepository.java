package com.dbex.LifeSkillSystem.repository;

import com.dbex.LifeSkillSystem.entity.ContentDocument;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.elasticsearch.annotations.Query;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ContentRepository extends ElasticsearchRepository<ContentDocument, Long> {

    /**
     * 根据文章分类查询文档
     */
    List<ContentDocument> findByCategory(String category);

    /**
     * 根据文章状态查询文档
     */
    List<ContentDocument> findByStatus(String status);

    @Query("{\"bool\": {\"must\": [{\"match\": {\"status\": \"?1\"}}, {\"multi_match\": {\"query\": \"?0\", \"fields\": [\"title^2\", \"preview\"]}}]}}")
    Page<ContentDocument> searchFullText(String keyword, String status, Pageable pageable);

    @Query("{\"bool\": {\"must\": [{\"match\": {\"status\": \"?1\"}}, {\"match\": {\"category\": \"?2\"}}, {\"multi_match\": {\"query\": \"?0\", \"fields\": [\"title^2\", \"preview\"]}}]}}")
    Page<ContentDocument> searchFullTextWithCategory(String keyword, String status, String category, Pageable pageable);

    @Query("{\"bool\": {\"must\": [{\"match\": {\"status\": \"?0\"}}]}}")
    Page<ContentDocument> searchAll(String status, Pageable pageable);

    @Query("{\"bool\": {\"must\": [{\"match\": {\"status\": \"?0\"}}, {\"match\": {\"category\": \"?1\"}}]}}")
    Page<ContentDocument> searchAllWithCategory(String status, String category, Pageable pageable);
}
