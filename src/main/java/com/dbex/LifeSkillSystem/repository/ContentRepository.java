package com.dbex.LifeSkillSystem.repository;

import com.dbex.LifeSkillSystem.entity.ContentDocument;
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
}
