package com.dbex.LifeSkillSystem.service;

import com.dbex.LifeSkillSystem.Dao.StatisticsDao;
import com.dbex.LifeSkillSystem.Dao.UsersDao; // 假设你需要统计用户数
import com.dbex.LifeSkillSystem.entity.Statistics;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class StatisticsService {

    @Autowired
    private StatisticsDao statisticsDao;

    // 如果你需要统计用户数量，这里可以注入 UsersDao
    // @Autowired
    // private UsersDao usersDao;

    /**
     * 手动添加一条统计记录
     */
    public boolean addStatistics(Statistics statistics) {
        return statisticsDao.insert(statistics) > 0;
    }

    /**
     * 获取所有统计列表
     */
    public List<Statistics> getAllStatistics() {
        return statisticsDao.findAll();
    }

    /**
     * 根据类型筛选 (如 '日活跃', '内容量')
     */
    public List<Statistics> getStatisticsByType(String type) {
        return statisticsDao.findByType(type);
    }

    /**
     * 删除统计
     */
    public boolean deleteStatistics(Long statId) {
        return statisticsDao.deleteById(statId) > 0;
    }

    /**
     * 【模拟业务】生成今天的“日活跃”统计数据
     * 在实际项目中，这里会调用 usersDao.count() 或者查询登录日志表
     */
    public boolean generateDailyUserStat() {
        // 1. 模拟计算过程 (假设查库得知今天有 100 个活跃用户)
        // int activeCount = usersDao.countActiveUsers(); // 假代码
        int activeCount = 100; // 模拟数据

        // 2. 创建统计对象
        Statistics stat = new Statistics();
        stat.setStatType("日活跃");
        stat.setResult(String.valueOf(activeCount)); // 将数字转为字符串存入
        stat.setDateRange(LocalDate.now().toString()); // 存入今天的日期 e.g. "2023-12-12"

        // 3. 保存到数据库
        return statisticsDao.insert(stat) > 0;
    }
}