package com.dbex.LifeSkillSystem.Dao;

import com.dbex.LifeSkillSystem.entity.Announcement;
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
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Repository
public class AnnouncementDao {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    // 自动映射：announcement_id -> announcementId
    private final RowMapper<Announcement> rowMapper = new BeanPropertyRowMapper<>(Announcement.class);

    // --- 1. 新增公告 ---
//    ================kuang=============
    public int insert(Announcement announcement) {
        String sql = "INSERT INTO announcement(type, title, body, views, status) VALUES(?, ?, ?, ?, ?)";

        KeyHolder keyHolder = new GeneratedKeyHolder();
        int rows = jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, announcement.getType());
            ps.setString(2, announcement.getTitle());
            ps.setString(3, announcement.getBody());
            ps.setObject(4, announcement.getViews()); // 使用 setObject 处理可能的 null 或 int
            ps.setString(5, announcement.getStatus());
            return ps;
        }, keyHolder);

        if (keyHolder.getKeys() != null && !keyHolder.getKeys().isEmpty()) {
            // 从返回的键值映射中获取 word_id
            Number generatedId = (Number) keyHolder.getKeys().get("announcement_id");
            if (generatedId != null) {
                announcement.setAnnouncementId(generatedId.longValue());
            }
        }
        return rows;
    }

    // --- 2. 删除公告 ---
    public int deleteById(Long announcementId) {
        String sql = "DELETE FROM announcement WHERE announcement_id = ?";
        return jdbcTemplate.update(sql, announcementId);
    }

    // --- 3. 批量删除公告 ---
    // JDBC 没有 foreach 标签，需要手动拼接占位符 (?,?,?)
    public int deleteBatch(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return 0;
        }
        // 生成占位符字符串，例如: "?, ?, ?"
        String placeholders = String.join(",", Collections.nCopies(ids.size(), "?"));
        String sql = "DELETE FROM announcement WHERE announcement_id IN (" + placeholders + ")";

        // 将 List 转为 Array 传给 update
        return jdbcTemplate.update(sql, ids.toArray());
    }

    // --- 4. 更新公告 ---
    public int update(Announcement announcement) {
        String sql = "UPDATE announcement SET type = ?, title = ?, body = ?, status = ?, views = ? WHERE announcement_id = ?";
        return jdbcTemplate.update(sql,
                announcement.getType(),
                announcement.getTitle(),
                announcement.getBody(),
                announcement.getStatus(),
                announcement.getViews(),
                announcement.getAnnouncementId());
    }

    //====================kuang==========
    public int updatebyId(Announcement announcement, Long announcementId) {
        String sql = "UPDATE announcement SET type = ?, title = ?, body = ?, status = ?, views = ? WHERE announcement_id = ?";
        return jdbcTemplate.update(sql,
                announcement.getType(),
                announcement.getTitle(),
                announcement.getBody(),
                announcement.getStatus(),
                announcement.getViews(),
                announcementId);
    }

    // --- 5. 更新公告状态 ---
    public int updateStatus(Long announcementId, String status) {
        String sql = "UPDATE announcement SET status = ? WHERE announcement_id = ?";
        return jdbcTemplate.update(sql, status, announcementId);
    }

    // --- 6. 增加浏览量 ---
    public int incrementViews(Long announcementId) {
        String sql = "UPDATE announcement SET views = views + 1 WHERE announcement_id = ?";
        return jdbcTemplate.update(sql, announcementId);
    }

    // --- 7. 根据ID查询公告 ---
    public Announcement findById(Long announcementId) {
        String sql = "SELECT * FROM announcement WHERE announcement_id = ?";
        try {
            return jdbcTemplate.queryForObject(sql, rowMapper, announcementId);
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }

    // --- 8. 查询所有公告 ---
    public List<Announcement> findAll() {
        String sql = "SELECT * FROM announcement ORDER BY announcement_id DESC";
        return jdbcTemplate.query(sql, rowMapper);
    }

    // --- 9. 查询活跃公告（发布中） ---
    public List<Announcement> findActive() {
        String sql = "SELECT * FROM announcement WHERE status = '发布中' ORDER BY announcement_id DESC";
        return jdbcTemplate.query(sql, rowMapper);
    }

    // --- 10. 按类型查询公告 ---
    public List<Announcement> findByType(String type) {
        String sql = "SELECT * FROM announcement WHERE type = ? ORDER BY announcement_id DESC";
        return jdbcTemplate.query(sql, rowMapper, type);
    }

    // --- 11. 按状态查询公告 ---
    public List<Announcement> findByStatus(String status) {
        String sql = "SELECT * FROM announcement WHERE status = ? ORDER BY announcement_id DESC";
        return jdbcTemplate.query(sql, rowMapper, status);
    }

    // --- 12. 按类型和状态查询 ---
    public List<Announcement> findByTypeAndStatus(String type, String status) {
        String sql = "SELECT * FROM announcement WHERE type = ? AND status = ? ORDER BY announcement_id DESC";
        return jdbcTemplate.query(sql, rowMapper, type, status);
    }

    // --- 13. 搜索公告（按标题或内容） ---
    public List<Announcement> searchByKeyword(String keyword) {
        // 在 JDBC 中，LIKE 的 % 需要手动拼接
        String searchPattern = "%" + keyword + "%";
        String sql = "SELECT * FROM announcement WHERE title LIKE ? OR body LIKE ? ORDER BY announcement_id DESC";
        return jdbcTemplate.query(sql, rowMapper, searchPattern, searchPattern);
    }

    // --- 14. 热门公告（按浏览量排序） ---
    public List<Announcement> findPopular(int limit) {
        String sql = "SELECT * FROM announcement WHERE status = '发布中' ORDER BY views DESC LIMIT ?";
        return jdbcTemplate.query(sql, rowMapper, limit);
    }

    // --- 15. 分页查询公告 ---
    public List<Announcement> findByPage(int offset, int pageSize) {
        String sql = "SELECT * FROM announcement ORDER BY announcement_id DESC LIMIT ? OFFSET ?";
        return jdbcTemplate.query(sql, rowMapper, pageSize, offset);
    }

    // --- 16. 按状态分页查询 ---
    public List<Announcement> findByPageWithStatus(String status, int offset, int pageSize) {
        String sql = "SELECT * FROM announcement WHERE status = ? ORDER BY announcement_id DESC LIMIT ? OFFSET ?";
        return jdbcTemplate.query(sql, rowMapper, status, pageSize, offset);
    }

    // --- 17. 获取公告总数 ---
    public int countAll() {
        String sql = "SELECT COUNT(*) FROM announcement";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class);
        return count != null ? count : 0;
    }

    // --- 18. 按状态统计数量 ---
    public int countByStatus(String status) {
        String sql = "SELECT COUNT(*) FROM announcement WHERE status = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, status);
        return count != null ? count : 0;
    }

    // --- 19. 获取总浏览量 ---
    public int sumViews() {
        // COALESCE 防止 sum 返回 null
        String sql = "SELECT COALESCE(SUM(views), 0) FROM announcement";
        Integer sum = jdbcTemplate.queryForObject(sql, Integer.class);
        return sum != null ? sum : 0;
    }
}