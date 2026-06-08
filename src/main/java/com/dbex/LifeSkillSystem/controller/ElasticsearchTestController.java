package com.dbex.LifeSkillSystem.controller;

import com.dbex.LifeSkillSystem.common.Result;
import com.dbex.LifeSkillSystem.entity.ContentDocument;
import com.dbex.LifeSkillSystem.repository.ContentRepository;
import com.dbex.LifeSkillSystem.service.ElasticsearchService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.data.elasticsearch.core.IndexOperations;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/test/es")
@CrossOrigin(origins = "*")
public class ElasticsearchTestController {

    @Autowired
    private ElasticsearchService elasticsearchService;

    @Autowired
    private ElasticsearchOperations elasticsearchOperations;

    @Autowired
    private ContentRepository contentRepository;

    /**
     * 测试 ES 连接 (Ping)
     * GET http://localhost:8888/api/test/es/ping
     */
    @GetMapping("/ping")
    public Result<?> ping() {
        try {
            // 通过尝试检测一个不存在的索引来测试与 ES 的连接连通性
            elasticsearchService.indexExists("ping_test_non_existent");
            return Result.success("Elasticsearch 连接成功，Ping 正常", Map.of("connected", true));
        } catch (Exception e) {
            return Result.error(500, "Elasticsearch 连接异常: " + e.getMessage());
        }
    }

    /**
     * 创建索引
     * POST http://localhost:8888/api/test/es/index/create?index=test_index
     */
    @PostMapping("/index/create")
    public Result<?> createIndex(@RequestParam String index) {
        boolean success = elasticsearchService.createIndex(index);
        if (success) {
            return Result.success("索引创建成功: " + index, null);
        } else {
            return Result.error(400, "索引创建失败，可能已存在或连接发生异常");
        }
    }

    /**
     * 删除索引
     * DELETE http://localhost:8888/api/test/es/index/delete?index=test_index
     */
    @DeleteMapping("/index/delete")
    public Result<?> deleteIndex(@RequestParam String index) {
        boolean success = elasticsearchService.deleteIndex(index);
        if (success) {
            return Result.success("索引删除成功: " + index, null);
        } else {
            return Result.error(400, "索引删除失败，可能不存在或连接发生异常");
        }
    }

    /**
     * 写入测试文档
     * POST http://localhost:8888/api/test/es/doc/save?index=test_index&id=1
     * Content-Type: application/json
     * Body: { "name": "test", "content": "Elasticsearch integration test" }
     */
    @PostMapping("/doc/save")
    public Result<?> saveDoc(@RequestParam String index, @RequestParam String id, @RequestBody Map<String, Object> body) {
        boolean success = elasticsearchService.saveDocument(index, id, body);
        if (success) {
            return Result.success("文档写入成功", Map.of("index", index, "id", id));
        } else {
            return Result.error(500, "文档写入失败");
        }
    }

    /**
     * 读取测试文档
     * GET http://localhost:8888/api/test/es/doc/get?index=test_index&id=1
     */
    @GetMapping("/doc/get")
    public Result<?> getDoc(@RequestParam String index, @RequestParam String id) {
        Map<?, ?> doc = elasticsearchService.getDocument(index, id, Map.class);
        if (doc != null) {
            return Result.success("文档获取成功", doc);
        } else {
            return Result.error(404, "文档未找到，索引: " + index + ", ID: " + id);
        }
    }

    /**
     * 初始化内容索引和 Mapping
     * POST http://localhost:8888/api/test/es/content/init
     */
    @PostMapping("/content/init")
    public Result<?> initContentIndex() {
        try {
            IndexOperations indexOps = elasticsearchOperations.indexOps(ContentDocument.class);
            if (!indexOps.exists()) {
                indexOps.create();
                indexOps.putMapping(indexOps.createMapping(ContentDocument.class));
                return Result.success("内容索引 life_skill_content 创建与 Mapping 配置成功", null);
            }
            return Result.success("内容索引 life_skill_content 已存在，无需初始化", null);
        } catch (Exception e) {
            return Result.error(500, "初始化内容索引失败: " + e.getMessage());
        }
    }

    /**
     * 写入一条符合 ContentDocument 结构的测试数据
     * POST http://localhost:8888/api/test/es/content/save-test
     */
    @PostMapping("/content/save-test")
    public Result<?> saveTestContent() {
        try {
            ContentDocument doc = new ContentDocument(
                1001L, 
                2001L, 
                "系统推荐", 
                "5分钟极速学会健康西红柿炒鸡蛋", 
                "西红柿炒鸡蛋，又名番茄炒蛋。是普通家庭里最常见的一道美味佳肴。本攻略教你如何在5分钟内学会最正宗的做法...", 
                "美食烹饪", 
                999, 
                300, 
                new Date(), 
                "已发布"
            );
            ContentDocument savedDoc = contentRepository.save(doc);
            return Result.success("测试文章文档写入成功", savedDoc);
        } catch (Exception e) {
            return Result.error(500, "测试文章文档写入失败: " + e.getMessage());
        }
    }

    /**
     * 读取刚才写入的测试数据
     * GET http://localhost:8888/api/test/es/content/get-test
     */
    @GetMapping("/content/get-test")
    public Result<?> getTestContent() {
        try {
            Optional<ContentDocument> doc = contentRepository.findById(1001L);
            if (doc.isPresent()) {
                return Result.success("测试文章文档获取成功", doc.get());
            } else {
                return Result.error(404, "未找到测试文章文档 (ID: 1001)");
            }
        } catch (Exception e) {
            return Result.error(500, "测试文章文档获取失败: " + e.getMessage());
        }
    }
}
