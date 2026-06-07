package com.dbex.LifeSkillSystem.controller;

import com.dbex.LifeSkillSystem.common.Result;
import com.dbex.LifeSkillSystem.service.LeaderboardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/leaderboard")
@CrossOrigin(origins = "*")
public class LeaderboardController {

    @Autowired
    private LeaderboardService leaderboardService;

    /**
     * 获取热门文章 TOP 10
     * URL: /api/leaderboard/contents
     */
    @GetMapping("/contents")
    public Result<?> getHotContents() {
        try {
            List<Map<String, Object>> list = leaderboardService.getHotContentsTop10();
            return Result.success("查询成功", list);
        } catch (Exception e) {
            return Result.error(500, "获取热门内容排行榜失败: " + e.getMessage());
        }
    }

    /**
     * 获取热门作者 TOP 10
     * URL: /api/leaderboard/authors
     */
    @GetMapping("/authors")
    public Result<?> getHotAuthors() {
        try {
            List<Map<String, Object>> list = leaderboardService.getHotAuthorsTop10();
            return Result.success("查询成功", list);
        } catch (Exception e) {
            return Result.error(500, "获取热门作者排行榜失败: " + e.getMessage());
        }
    }
}
