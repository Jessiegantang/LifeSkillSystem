package com.dbex.LifeSkillSystem.Dao;

import com.dbex.LifeSkillSystem.entity.Users;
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
import java.util.Map;

@Repository
public class UsersDao {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    // 自动映射：user_id -> userId, account_status -> accountStatus 等
    private final RowMapper<Users> rowMapper = new BeanPropertyRowMapper<>(Users.class);

    // --- 1. 新增用户 (注册) ---
    public int insert(Users user) {
        String sql = "INSERT INTO users(username, password, email, role, account_status, register_time) " +
                "VALUES(?, ?, ?, ?, ?, ?)";

        KeyHolder keyHolder = new GeneratedKeyHolder();

        int rows = jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, user.getUsername());
            ps.setString(2, user.getPassword());
            ps.setString(3, user.getEmail());
            ps.setString(4, user.getRole());
            ps.setString(5, user.getAccountStatus());
            ps.setObject(6, user.getRegisterTime());
            return ps;
        }, keyHolder);

        // 回填生成的 user_id
        if (keyHolder.getKeys() != null && !keyHolder.getKeys().isEmpty()) {
            Map<String, Object> keys = keyHolder.getKeys();

            // 尝试不同的大小写（PostgreSQL 可能返回小写列名）
            Object userIdValue = keys.get("user_id");
            if (userIdValue == null) {
                userIdValue = keys.get("USER_ID");
            }
            if (userIdValue == null) {
                userIdValue = keys.get("userId");
            }

            // 如果还是找不到，可以尝试获取第一个数值类型的值
            if (userIdValue == null) {
                for (Object value : keys.values()) {
                    if (value instanceof Number) {
                        userIdValue = value;
                        break;
                    }
                }
            }

            if (userIdValue != null) {
                user.setUserId(((Number) userIdValue).longValue());
            }
        }

        return rows;
    }

    // --- 2. 根据用户名查询 (用于登录) ---
    public Users findByUsername(String username) {
        String sql = "SELECT * FROM users WHERE username = ?";
        try {
            return jdbcTemplate.queryForObject(sql, rowMapper, username);
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }

    // --- 3. 根据用户名和密码查询 (用于登录验证) ---
    public Users findByUsernameAndPassword(String username, String password) {
        String sql = "SELECT * FROM users WHERE username = ? AND password = ?";
        try {
            return jdbcTemplate.queryForObject(sql, rowMapper, username, password);
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }

    // --- 4. 根据ID查询 (用于获取个人信息) ---
    public Users findById(Long userId) {
        String sql = "SELECT * FROM users WHERE user_id = ?";
        try {
            return jdbcTemplate.queryForObject(sql, rowMapper, userId);
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }

    // --- 5. 更新个人信息 (邮箱, 密码) ---
    public int updateInfo(Users user) {
        String sql = "UPDATE users SET email = ?, password = ? WHERE user_id = ?";
        return jdbcTemplate.update(sql, user.getEmail(), user.getPassword(), user.getUserId());
    }

    // --- 6. 更新密码 ---
    public boolean updatePassword(String username, String newPassword) {
        String sql = "UPDATE users SET password = ? WHERE username = ?";
        int rows = jdbcTemplate.update(sql, newPassword, username);
        return rows > 0;
    }

    // --- 7. 管理员修改用户状态 ---
    public int updateStatus(Long userId, String accountStatus) {
        String sql = "UPDATE users SET account_status = ? WHERE user_id = ?";
        return jdbcTemplate.update(sql, accountStatus, userId);
    }

    // --- 8. 获取所有用户列表 (管理员用) ---
    public List<Users> findAll() {
        String sql = "SELECT * FROM users ORDER BY user_id DESC";
        return jdbcTemplate.query(sql, rowMapper);
    }

    // --- 9. 检查用户名是否存在 ---
    public boolean existsByUsername(String username) {
        String sql = "SELECT COUNT(*) FROM users WHERE username = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, username);
        return count != null && count > 0;
    }

    // --- 10. 更新用户信息（完整）---
    public int update(Users user) {
        String sql = "UPDATE users SET username = ?, email = ?, role = ?, account_status = ? " +
                "WHERE user_id = ?";
        return jdbcTemplate.update(sql,
                user.getUsername(),
                user.getEmail(),
                user.getRole(),
                user.getAccountStatus(),
                user.getUserId());
    }

    // --- 11. 删除用户 ---
    public int delete(Long userId) {
        String sql = "DELETE FROM users WHERE user_id = ?";
        return jdbcTemplate.update(sql, userId);
    }
}