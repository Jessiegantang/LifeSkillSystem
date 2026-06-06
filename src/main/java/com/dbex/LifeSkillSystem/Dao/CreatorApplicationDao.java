package com.dbex.LifeSkillSystem.Dao;

import com.dbex.LifeSkillSystem.entity.CreatorApplication;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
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
public class CreatorApplicationDao {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    // 自动映射：application_id -> applicationId, user_id -> userId, apply_time -> applyTime
    private final RowMapper<CreatorApplication> rowMapper = new BeanPropertyRowMapper<>(CreatorApplication.class);

    // --- 1. 提交申请 (新增) ---
    public int insert(CreatorApplication application) {
        String sql = "INSERT INTO creatorapplication(user_id, type, status, apply_time) " +
                "VALUES(?, ?, ?, ?)";

        KeyHolder keyHolder = new GeneratedKeyHolder();
        int rows = jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setObject(1, application.getUserId());
            ps.setString(2, application.getType());
            ps.setString(3, application.getStatus());
            ps.setObject(4, application.getApplyTime()); // LocalDateTime
            return ps;
        }, keyHolder);

        // 回填自增主键
        if (keyHolder.getKey() != null) {
            application.setApplicationId(keyHolder.getKey().longValue());
        }
        return rows;
    }

    // --- 2. 根据ID查询单条申请 ---
    public CreatorApplication findById(Long applicationId) {
        String sql = "SELECT * FROM creatorapplication WHERE application_id = ?";
        try {
            return jdbcTemplate.queryForObject(sql, rowMapper, applicationId);
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }

    // --- 3. 查询某用户的所有申请 ---
    public List<CreatorApplication> findByUserId(Long userId) {
        String sql = "SELECT * FROM creatorapplication WHERE user_id = ?";
        return jdbcTemplate.query(sql, rowMapper, userId);
    }

    // --- 4. 查询所有申请 (管理员用，按状态筛选) ---
    public List<CreatorApplication> findByStatus(String status) {
        String sql = "SELECT * FROM creatorapplication WHERE status = ? ";
        return jdbcTemplate.query(sql, rowMapper, status);
    }

    //===================kuang
    public List<CreatorApplication> findAll() {
        String sql = "SELECT * FROM creatorapplication";
        return jdbcTemplate.query(sql, rowMapper);
    }



    // --- 5. 更新审核状态 ---
    public int updateStatus(Long applicationId, String status) {
        String sql = "UPDATE creatorapplication SET status = ? WHERE application_id = ?";
        return jdbcTemplate.update(sql, status, applicationId);
    }

}