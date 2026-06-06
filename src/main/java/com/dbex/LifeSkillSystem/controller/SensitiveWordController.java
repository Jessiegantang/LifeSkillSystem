package com.dbex.LifeSkillSystem.controller;

import com.dbex.LifeSkillSystem.entity.SensitiveWord;
import com.dbex.LifeSkillSystem.service.SensitiveWordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 敏感词管理控制器
 * 主要供管理员使用
 */
@RestController
@RequestMapping("/api/sensitive-words")
@CrossOrigin // 允许跨域
public class SensitiveWordController {

    @Autowired
    private SensitiveWordService sensitiveWordService;

    /**
     * 1. 获取所有敏感词列表
     * URL: /api/sensitive-words/list
     * 请求方式: GET
     */
    @GetMapping("/list")
    public List<SensitiveWord> getAllSensitiveWords() {
        return sensitiveWordService.getAllWords();
    }

    /**
     * 2. 添加敏感词
     * URL: /api/sensitive-words/add
     * 请求方式: POST
     * 参数示例: { "word": "笨蛋", "wordType": "其他", "status": "启用" }
     */
    @PostMapping("/add")
    public String addSensitiveWord(@RequestBody SensitiveWord sensitiveWord) {
        if (sensitiveWord.getWord() == null || sensitiveWord.getWord().isEmpty()) {
            return "敏感词不能为空";
        }
        boolean success = sensitiveWordService.addSensitiveWord(sensitiveWord);
        if (success) {
            return "添加成功";
        } else {
            return "添加失败，该词可能已存在";
        }
    }

    /**
     * 3. 删除敏感词
     * URL: /api/sensitive-words/delete/1
     * 请求方式: DELETE (也可以用 POST)
     */
    @DeleteMapping("/delete/{wordId}")
    public String deleteSensitiveWord(@PathVariable Long wordId) {
        boolean success = sensitiveWordService.deleteSensitiveWord(wordId);
        return success ? "删除成功" : "删除失败，ID可能不存在";
    }

    /**
     * 4. 修改敏感词 (例如修改状态为禁用，或修改类型)
     * URL: /api/sensitive-words/update
     * 请求方式: PUT (或 POST)
     * 参数示例: { "wordId": 1, "word": "笨蛋", "wordType": "侮辱", "status": "禁用" }
     */
    @PutMapping("/update")
    public String updateSensitiveWord(@RequestBody SensitiveWord sensitiveWord) {
        boolean success = sensitiveWordService.updateSensitiveWord(sensitiveWord);
        return success ? "修改成功" : "修改失败";
    }

    /**
     * 5. 【测试用】敏感词过滤测试
     * 这个接口仅用于测试效果，实际发布文章时，会在 ContentService 内部调用
     * URL: /api/sensitive-words/test-filter
     * 请求方式: POST
     * 参数(Query): ?text=你是笨蛋吗
     */
    @PostMapping("/test-filter")
    public String testFilter(@RequestParam String text) {
        String result = sensitiveWordService.filterText(text);
        return "过滤前: " + text + "\n过滤后: " + result;
    }
}