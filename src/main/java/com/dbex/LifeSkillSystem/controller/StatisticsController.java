package com.dbex.LifeSkillSystem.controller;

import com.dbex.LifeSkillSystem.entity.Statistics;
import com.dbex.LifeSkillSystem.service.StatisticsService;
import com.dbex.LifeSkillSystem.common.Result;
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
    public Result<?> getAllStatistics() {
        try {
            List<Statistics> list = statisticsService.getAllStatistics();
            return Result.success("查询成功", list);
        } catch (Exception e) {
            return Result.error(500, e.getMessage());
        }
    }

    /**
     * 2. 根据类型筛选数据
     * URL: /api/statistics/type?type=日活跃
     */
    @GetMapping("/type")
    public Result<?> getStatisticsByType(@RequestParam String type) {
        try {
            List<Statistics> list = statisticsService.getStatisticsByType(type);
            return Result.success("查询成功", list);
        } catch (Exception e) {
            return Result.error(500, e.getMessage());
        }
    }

    /**
     * 3. 手动录入一条统计数据 (通常是系统自动生成，但也可以手动加)
     * URL: /api/statistics/add
     */
    @PostMapping("/add")
    public Result<?> addStatistics(@RequestBody Statistics statistics) {
        try {
            boolean success = statisticsService.addStatistics(statistics);
            return success ? Result.success("添加成功", null) : Result.error(400, "添加失败");
        } catch (Exception e) {
            return Result.error(500, e.getMessage());
        }
    }

    /**
     * 4. 触发生成今日数据 (例如管理员点击“刷新今日报表”)
     * URL: /api/statistics/generate/daily
     */
    @PostMapping("/generate/daily")
    public Result<?> generateDailyStat() {
        try {
            boolean success = statisticsService.generateDailyUserStat();
            return success ? Result.success("今日报表生成成功", null) : Result.error(500, "生成失败");
        } catch (Exception e) {
            return Result.error(500, e.getMessage());
        }
    }

    /**
     * 5. 删除某条记录
     */
    @DeleteMapping("/delete/{statId}")
    public Result<?> deleteStatistics(@PathVariable Long statId) {
        try {
            boolean success = statisticsService.deleteStatistics(statId);
            return success ? Result.success("删除成功", null) : Result.error(400, "删除失败");
        } catch (Exception e) {
            return Result.error(500, e.getMessage());
        }
    }
}