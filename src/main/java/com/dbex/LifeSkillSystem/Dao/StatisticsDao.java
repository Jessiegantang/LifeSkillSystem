package com.dbex.LifeSkillSystem.Dao;

import com.dbex.LifeSkillSystem.entity.Statistics;
import com.dbex.LifeSkillSystem.mapper.StatisticsMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * StatisticsDao — 统计数据访问层
 *
 * <p><b>重构说明（v2）</b>：已从 JdbcTemplate 迁移至 MyBatis Mapper 模式。
 * 本类保持原有 Bean 名称和方法签名不变，Service 层零修改。
 * 实际 SQL 执行委托给 {@link StatisticsMapper}。
 */
@Repository
public class StatisticsDao {

    @Autowired
    private StatisticsMapper statisticsMapper;

    // --- 1. 新增一条统计记录 ---
    public int insert(Statistics statistics) {
        return statisticsMapper.insert(statistics);
    }

    // --- 2. 查询所有统计数据 ---
    public List<Statistics> findAll() {
        return statisticsMapper.findAll();
    }

    // --- 3. 根据类型查询 (例如只查 '日活跃') ---
    public List<Statistics> findByType(String statType) {
        return statisticsMapper.findByType(statType);
    }

    // --- 4. 删除统计记录 ---
    public int deleteById(Long statId) {
        return statisticsMapper.deleteById(statId);
    }

    // --- 5. 查询某段时间的数据 ---
    public List<Statistics> findByDateRange(String dateRange) {
        return statisticsMapper.findByDateRange(dateRange);
    }
}