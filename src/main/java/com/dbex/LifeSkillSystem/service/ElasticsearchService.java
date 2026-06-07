package com.dbex.LifeSkillSystem.service;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch.core.GetResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.stereotype.Service;

import java.io.IOException;

@Service
public class ElasticsearchService {

    @Autowired
    private ElasticsearchClient elasticsearchClient;

    @Autowired
    private ElasticsearchOperations elasticsearchOperations;

    // ==================== 基础索引操作 (Index Operations) ====================

    /**
     * 判断索引是否存在
     */
    public boolean indexExists(String indexName) {
        try {
            return elasticsearchClient.indices().exists(e -> e.index(indexName)).value();
        } catch (IOException e) {
            System.err.println("[ElasticsearchService] 检查索引是否存在时发生异常: " + indexName + ", 错误: " + e.getMessage());
            return false;
        }
    }

    /**
     * 创建索引
     */
    public boolean createIndex(String indexName) {
        try {
            if (!indexExists(indexName)) {
                elasticsearchClient.indices().create(c -> c.index(indexName));
                System.out.println("[ElasticsearchService] 索引创建成功: " + indexName);
                return true;
            }
            System.out.println("[ElasticsearchService] 索引已存在, 无需创建: " + indexName);
        } catch (IOException e) {
            System.err.println("[ElasticsearchService] 创建索引时发生异常: " + indexName + ", 错误: " + e.getMessage());
        }
        return false;
    }

    /**
     * 删除索引
     */
    public boolean deleteIndex(String indexName) {
        try {
            if (indexExists(indexName)) {
                elasticsearchClient.indices().delete(d -> d.index(indexName));
                System.out.println("[ElasticsearchService] 索引删除成功: " + indexName);
                return true;
            }
            System.out.println("[ElasticsearchService] 索引不存在, 无法删除: " + indexName);
        } catch (IOException e) {
            System.err.println("[ElasticsearchService] 删除索引时发生异常: " + indexName + ", 错误: " + e.getMessage());
        }
        return false;
    }

    // ==================== 基础文档操作 (Document Operations) ====================

    /**
     * 保存或更新文档
     */
    public boolean saveDocument(String indexName, String id, Object doc) {
        try {
            elasticsearchClient.index(i -> i
                    .index(indexName)
                    .id(id)
                    .document(doc)
            );
            System.out.println("[ElasticsearchService] 文档保存/更新成功, 索引: " + indexName + ", ID: " + id);
            return true;
        } catch (IOException e) {
            System.err.println("[ElasticsearchService] 保存/更新文档时发生异常, 索引: " + indexName + ", ID: " + id + ", 错误: " + e.getMessage());
            return false;
        }
    }

    /**
     * 获取文档
     */
    public <T> T getDocument(String indexName, String id, Class<T> clazz) {
        try {
            GetResponse<T> response = elasticsearchClient.get(g -> g
                    .index(indexName)
                    .id(id), clazz
            );
            if (response.found()) {
                return response.source();
            }
            System.out.println("[ElasticsearchService] 未找到文档, 索引: " + indexName + ", ID: " + id);
        } catch (IOException e) {
            System.err.println("[ElasticsearchService] 获取文档时发生异常, 索引: " + indexName + ", ID: " + id + ", 错误: " + e.getMessage());
        }
        return null;
    }

    /**
     * 删除文档
     */
    public boolean deleteDocument(String indexName, String id) {
        try {
            elasticsearchClient.delete(d -> d
                    .index(indexName)
                    .id(id)
            );
            System.out.println("[ElasticsearchService] 文档删除成功, 索引: " + indexName + ", ID: " + id);
            return true;
        } catch (IOException e) {
            System.err.println("[ElasticsearchService] 删除文档时发生异常, 索引: " + indexName + ", ID: " + id + ", 错误: " + e.getMessage());
            return false;
        }
    }
}
