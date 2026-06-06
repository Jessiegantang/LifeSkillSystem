package com.dbex.LifeSkillSystem.controller;

import com.dbex.LifeSkillSystem.entity.Statistics;
import com.dbex.LifeSkillSystem.service.StatisticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/statistics")
@CrossOrigin // 允许前端跨域
public class StatisticsController {

    @Autowired
    private StatisticsService statisticsService;

    /**
     * 1. 获取所有统计数据
     * URL: /api/statistics/list
     */
    @GetMapping("/list")
    public List<Statistics> getAllStatistics() {
        return statisticsService.getAllStatistics();
    }

    /**
     * 2. 根据类型筛选数据
     * URL: /api/statistics/type?type=日活跃
     */
    @GetMapping("/type")
    public List<Statistics> getStatisticsByType(@RequestParam String type) {
        return statisticsService.getStatisticsByType(type);
    }

    /**
     * 3. 手动录入一条统计数据 (通常是系统自动生成，但也可以手动加)
     * URL: /api/statistics/add
     */
    @PostMapping("/add")
    public String addStatistics(@RequestBody Statistics statistics) {
        boolean success = statisticsService.addStatistics(statistics);
        return success ? "添加成功" : "添加失败";
    }

    /**
     * 4. 触发生成今日数据 (例如管理员点击“刷新今日报表”)
     * URL: /api/statistics/generate/daily
     */
    @PostMapping("/generate/daily")
    public String generateDailyStat() {
        boolean success = statisticsService.generateDailyUserStat();
        return success ? "今日报表生成成功" : "生成失败";
    }

    /**
     * 5. 删除某条记录
     */
    @DeleteMapping("/delete/{statId}")
    public String deleteStatistics(@PathVariable Long statId) {
        boolean success = statisticsService.deleteStatistics(statId);
        return success ? "删除成功" : "删除失败";
    }
}