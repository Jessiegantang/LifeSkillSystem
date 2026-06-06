package com.dbex.LifeSkillSystem.Dao;

import com.dbex.LifeSkillSystem.entity.Statistics;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;

@Repository
public class StatisticsDao {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    // 自动映射：stat_id -> statId, stat_type -> statType, date_range -> dateRange
    private final RowMapper<Statistics> rowMapper = new BeanPropertyRowMapper<>(Statistics.class);

    // --- 1. 新增一条统计记录 ---
    public int insert(Statistics statistics) {
        String sql = "INSERT INTO statistics(stat_type, result, date_range) VALUES(?, ?, ?)";

        KeyHolder keyHolder = new GeneratedKeyHolder();
        int rows = jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, statistics.getStatType());
            ps.setString(2, statistics.getResult());
            ps.setString(3, statistics.getDateRange());
            return ps;
        }, keyHolder);

        if (keyHolder.getKey() != null) {
            statistics.setStatId(keyHolder.getKey().longValue());
        }
        return rows;
    }

    // --- 2. 查询所有统计数据 ---
    public List<Statistics> findAll() {
        String sql = "SELECT * FROM statistics ORDER BY stat_id DESC";
        return jdbcTemplate.query(sql, rowMapper);
    }

    // --- 3. 根据类型查询 (例如只查 '日活跃') ---
    public List<Statistics> findByType(String statType) {
        String sql = "SELECT * FROM statistics WHERE stat_type = ? ORDER BY date_range DESC";
        return jdbcTemplate.query(sql, rowMapper, statType);
    }

    // --- 4. 删除统计记录 ---
    public int deleteById(Long statId) {
        String sql = "DELETE FROM statistics WHERE stat_id = ?";
        return jdbcTemplate.update(sql, statId);
    }

    // --- 5. 查询某段时间的数据 ---
    public List<Statistics> findByDateRange(String dateRange) {
        String sql = "SELECT * FROM statistics WHERE date_range = ?";
        return jdbcTemplate.query(sql, rowMapper, dateRange);
    }
}