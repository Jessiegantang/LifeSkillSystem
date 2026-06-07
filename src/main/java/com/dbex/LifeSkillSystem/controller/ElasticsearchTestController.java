package com.dbex.LifeSkillSystem.controller;

import com.dbex.LifeSkillSystem.common.Result;
import com.dbex.LifeSkillSystem.service.ElasticsearchService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/test/es")
@CrossOrigin(origins = "*")
public class ElasticsearchTestController {

    @Autowired
    private ElasticsearchService elasticsearchService;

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
}
