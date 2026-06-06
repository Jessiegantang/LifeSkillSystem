package com.dbex.LifeSkillSystem.Dao;

import com.dbex.LifeSkillSystem.entity.Admin;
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
public class AdminDao {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    // 定义 RowMapper，用于将数据库查询结果转换为 Admin 对象
    // BeanPropertyRowMapper 会自动将下划线字段 (admin_id) 映射为驼峰属性 (adminId)
    private final RowMapper<Admin> rowMapper = new BeanPropertyRowMapper<>(Admin.class);

    // --- 1. 新增管理员 ---
//    =========kuang===========
    public int insert(Admin admin) {
        String sql = "INSERT INTO admin(admin_name, password, phone, email) VALUES(?, ?, ?, ?)";

        KeyHolder keyHolder = new GeneratedKeyHolder();

        int rows = jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, admin.getAdminName());
            ps.setString(2, admin.getPassword());
            ps.setString(3, admin.getPhone());
            ps.setString(4, admin.getEmail());
            return ps;
        }, keyHolder);

        // 回填生成的 ID
        if (keyHolder.getKeys() != null && !keyHolder.getKeys().isEmpty()) {
            Number generatedId = (Number) keyHolder.getKeys().get("admin_id");
            if (generatedId != null) {
                admin.setAdminId(generatedId.longValue());
            }
        }

        return rows;
    }

    // --- 2. 根据ID删除管理员 ---
    public int deleteById(Long adminId) {
        String sql = "DELETE FROM admin WHERE admin_id = ?";
        return jdbcTemplate.update(sql, adminId);
    }

    // --- 3. 更新管理员信息 ---
    public int update(Admin admin) {
        String sql = "UPDATE admin SET admin_name = ?, password = ?, phone = ?, email = ? WHERE admin_id = ?";
        return jdbcTemplate.update(sql,
                admin.getAdminName(),
                admin.getPassword(),
                admin.getPhone(),
                admin.getEmail(),
                admin.getAdminId());
    }

    // --- 4. 根据ID查询管理员 ---
    public Admin findById(Long adminId) {
        String sql = "SELECT * FROM admin WHERE admin_id = ?";
        try {
            return jdbcTemplate.queryForObject(sql, rowMapper, adminId);
        } catch (EmptyResultDataAccessException e) {
            return null; // 没查到返回 null，保持和 MyBatis 行为一致
        }
    }

    // --- 5. 根据管理员名称查询 ---
    public Admin findByAdminName(String adminName) {
        String sql = "SELECT * FROM admin WHERE admin_name = ?";
        try {
            return jdbcTemplate.queryForObject(sql, rowMapper, adminName);
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }

    // --- 6. 根据邮箱查询 ---
    public Admin findByEmail(String email) {
        String sql = "SELECT * FROM admin WHERE email = ?";
        try {
            return jdbcTemplate.queryForObject(sql, rowMapper, email);
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }

    // --- 7. 根据手机号查询 ---
    public Admin findByPhone(String phone) {
        String sql = "SELECT * FROM admin WHERE phone = ?";
        try {
            return jdbcTemplate.queryForObject(sql, rowMapper, phone);
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }

    // --- 8. 查询所有管理员 ---
    public List<Admin> findAll() {
        String sql = "SELECT * FROM admin ORDER BY admin_id DESC";
        return jdbcTemplate.query(sql, rowMapper);
    }

    // --- 9. 更新最后登录时间 ---
    public int updateLastLogin(Long adminId, String lastLogin) {
        String sql = "UPDATE admin SET last_login = ? WHERE admin_id = ?";
        return jdbcTemplate.update(sql, lastLogin, adminId);
    }

    // --- 10. 修改密码 ---
    public int changePassword(Long adminId, String oldPassword, String newPassword) {
        String sql = "UPDATE admin SET password = ? WHERE admin_id = ? AND password = ?";
        return jdbcTemplate.update(sql, newPassword, adminId, oldPassword);
    }

    // --- 11. 检查管理员是否存在 ---
    public int countByAdminName(String adminName) {
        String sql = "SELECT COUNT(*) FROM admin WHERE admin_name = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, adminName);
        return count != null ? count : 0;
    }

    // --- 12. 检查邮箱是否已存在 ---
    public int countByEmail(String email) {
        String sql = "SELECT COUNT(*) FROM admin WHERE email = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, email);
        return count != null ? count : 0;
    }

    // --- 13. 检查手机号是否已存在 ---
    public int countByPhone(String phone) {
        String sql = "SELECT COUNT(*) FROM admin WHERE phone = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, phone);
        return count != null ? count : 0;
    }

    // --- 14. 获取管理员总数 ---
    public int countAll() {
        String sql = "SELECT COUNT(*) FROM admin";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class);
        return count != null ? count : 0;
    }
}