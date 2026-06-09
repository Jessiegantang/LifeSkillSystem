package com.dbex.LifeSkillSystem.Dao;

import com.dbex.LifeSkillSystem.entity.Content;
import com.dbex.LifeSkillSystem.entity.ContentUser_view;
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
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

@Repository
public class ContentDao {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    // 自动映射：user_id -> userId, content_id -> contentId
    private final RowMapper<Content> rowMapper = new BeanPropertyRowMapper<>(Content.class);

    // --- 1. 新增内容 ---
    public int insert(Content content) {
        // ✅ 确认列名：user_id, status, title, body, category, views, admin_id, review_time, reject_reason
        String sql = "INSERT INTO content(user_id, status, title, body, category, views, admin_id, review_time, reject_reason) " +
                "VALUES(?, ?, ?, ?, ?, ?, ?, ?, ?)";

        KeyHolder keyHolder = new GeneratedKeyHolder();
        int rows = jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);

            // 1. user_id
            ps.setObject(1, content.getUserId());

            // 2. status
            ps.setString(2, content.getStatus());

            // 3. title
            ps.setString(3, content.getTitle());

            // 4. body
            ps.setString(4, content.getBody());

            // 5. category
            ps.setString(5, content.getCategory());

            // 6. views (防止 null)
            ps.setObject(6, content.getViews() == null ? 0 : content.getViews());

            // 7. admin_id
            ps.setObject(7, content.getAdminId());

            // 8. review_time (严谨的时间转换)
            if (content.getReviewTime() != null) {
                // 把 java.util.Date 转成 java.sql.Timestamp
                ps.setTimestamp(8, new java.sql.Timestamp(content.getReviewTime().getTime()));
            } else {
                // 如果时间为空，插入 NULL
                ps.setTimestamp(8, null);
            }

            // 9. reject_reason
            ps.setString(9, content.getRejectReason());

            return ps;
        }, keyHolder);

        // 获取返回的主键 ID
        java.util.Map<String, Object> keys = keyHolder.getKeys();
        if (keys != null && keys.containsKey("content_id")) {
            Object idVal = keys.get("content_id");
            content.setContentId(Long.parseLong(idVal.toString()));
        }
        return rows;
    }

    // --- 2. 删除内容 ---
    public int deleteById(Long contentId) {
        String sql = "DELETE FROM content WHERE content_id = ?";
        return jdbcTemplate.update(sql, contentId);
    }

    // --- 5. 更新内容 ---
    public int update(Content content) {
        String sql = "UPDATE content SET title = ?, body = ?, category = ?, status = ?, admin_id = ?, review_time = ?, reject_reason = ? " +
                "WHERE content_id = ?";
        return jdbcTemplate.update(sql,
                content.getTitle(),
                content.getBody(),
                content.getCategory(),
                content.getStatus(),
                content.getAdminId(),
                content.getReviewTime(),
                content.getRejectReason(),
                content.getContentId());
    }

    // --- 6. 更新内容状态 ---
    public int updateStatus(Long contentId, String status) {
        String sql = "UPDATE content SET status = ? WHERE content_id = ?";
        return jdbcTemplate.update(sql, status, contentId);
    }

    // 新增：更新内容状态与拒绝原因
    public int updateStatusWithReason(Long contentId, String status, String rejectReason) {
        String sql = "UPDATE content SET status = ?, reject_reason = ? WHERE content_id = ?";
        return jdbcTemplate.update(sql, status, rejectReason, contentId);
    }

    // --- 7. 审核内容 ---
    public int reviewContent(Long contentId, String status, Long adminId) {
        // NOW() 是数据库函数，可以直接写在 SQL 里
        String sql = "UPDATE content SET status = ?, admin_id = ?, review_time = NOW() WHERE content_id = ?";
        return jdbcTemplate.update(sql, status, adminId, contentId);
    }

    // --- 8. 增加浏览量 ---
    public int incrementViews(Long contentId) {
        String sql = "UPDATE content SET views = views + 1 WHERE content_id = ? AND status = '已发布'";
        return jdbcTemplate.update(sql, contentId);
    }

    // --- 9. 根据ID查询内容 ---
    public Content findById(Long contentId) {
        String sql = "SELECT * FROM content WHERE content_id = ?";
        try {
            return jdbcTemplate.queryForObject(sql, rowMapper, contentId);
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }

    // --- 10. 查询所有内容 ---
    public List<Content> findAll() {
        String sql = "SELECT * FROM content ORDER BY content_id DESC";
        return jdbcTemplate.query(sql, rowMapper);
    }

    // --- 11. 根据用户ID查询内容 ---
    public List<Content> findByUserId(Long userId) {
        String sql = "SELECT * FROM content WHERE user_id = ?";

        // jdbcTemplate.query 用来执行查询
        return jdbcTemplate.query(sql, new Object[]{userId}, new RowMapper<Content>() {
            @Override
            public Content mapRow(ResultSet rs, int rowNum) throws SQLException {
                // 把数据库查出来的"行"变成 Java 的 "Content对象"
                Content c = new Content();
                c.setContentId(rs.getLong("content_id")); // 注意：数据库列名是下划线
                c.setTitle(rs.getString("title"));
                c.setBody(rs.getString("body"));
                c.setCategory(rs.getString("category"));
                c.setUserId(rs.getLong("user_id"));
                c.setViews(rs.getInt("views"));
                c.setStatus(rs.getString("status"));
                c.setReviewTime(rs.getTimestamp("review_time")); // 假设你数据库有这个时间字段
                c.setRejectReason(rs.getString("reject_reason"));
                return c;
            }
        });
    }

    // --- 12. 按状态查询内容 ---
    public List<Content> findByStatus(String status) {
        String sql = "SELECT * FROM content WHERE status = ? ORDER BY content_id DESC";
        return jdbcTemplate.query(sql, rowMapper, status);
    }

    //==========================kuang start=================
    public List<ContentUser_view> findByStatus_con_user_view(String status,String category) {
        String sql = "SELECT * FROM content,users WHERE users.user_id=content.user_id and status=?";
        if (!("all-content".equals(category))){
            sql += "and category=? order by content_id";
            return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(ContentUser_view.class), status,category);

        }
        else{
            return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(ContentUser_view.class), status);
        }
    }
    public ContentUser_view findByConID_con_user_view(Long contentId) {
        String sql = "SELECT content_id,title,category,body,views,username,users.user_id,status,review_time FROM content,users WHERE users.user_id=content.user_id and content_id = ?";
        return jdbcTemplate.queryForObject(sql, new BeanPropertyRowMapper<>(ContentUser_view.class), contentId);
    }
    public List<ContentUser_view> findAll_con_user_view(String category) {
        if ("all-content".equals( category)){
            String sql = "SELECT * FROM content,users WHERE users.user_id=content.user_id order by content_id";
            return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(ContentUser_view.class));
        }
        else{
            String sql = "SELECT * FROM content,users WHERE users.user_id=content.user_id and category = ? order by content_id";
            return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(ContentUser_view.class), category);
        }
    }
//    =====================kuang end========================

    public List<ContentUser_view> findHotContentsByCategory_con_user_view(String category, int limit) {
        String sql = "SELECT c.content_id, c.title, c.body, c.category, u.username, c.views, c.user_id, c.status, c.review_time " +
                     "FROM content c LEFT JOIN users u ON c.user_id = u.user_id " +
                     "WHERE c.category = ? AND c.status = '已发布' " +
                     "ORDER BY c.views DESC LIMIT ?";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(ContentUser_view.class), category, limit);
    }

    public int countByCategoryAndStatus(String category, String status) {
        String sql = "SELECT COUNT(*) FROM content WHERE category = ? AND status = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, category, status);
        return count != null ? count : 0;
    }



    // --- 13. 按分类查询内容 ---
    public List<Content> findByCategory(String category) {
        String sql = "SELECT * FROM content WHERE category = ? ORDER BY content_id DESC";
        return jdbcTemplate.query(sql, rowMapper, category);
    }

    // --- 14. 按分类和状态查询 ---
    public List<Content> findByCategoryAndStatus(String category, String status) {
        String sql = "SELECT * FROM content WHERE category = ? AND status = ? ORDER BY content_id DESC";
        return jdbcTemplate.query(sql, rowMapper, category, status);
    }

    // --- 16. 搜索内容（按标题或内容） ---
    public List<Content> searchByKeyword(String keyword) {
        String searchPattern = "%" + keyword + "%";
        String sql = "SELECT * FROM content WHERE title LIKE ? OR body LIKE ? ORDER BY content_id DESC";
        return jdbcTemplate.query(sql, rowMapper, searchPattern, searchPattern);
    }

    // --- 17. 热门内容（按浏览量排序，只查询已发布） ---
    public List<Content> findPopular(int limit) {
        String sql = "SELECT * FROM content WHERE status = '已发布' ORDER BY views DESC LIMIT ?";
        return jdbcTemplate.query(sql, rowMapper, limit);
    }

    // --- 18. 分页查询内容 ---
    public List<Content> findByPage(int offset, int pageSize) {
        String sql = "SELECT * FROM content ORDER BY content_id DESC LIMIT ? OFFSET ?";
        return jdbcTemplate.query(sql, rowMapper, pageSize, offset);
    }

    // --- 20. 按用户分页查询 ---
    public List<Content> findByPageWithUserId(Long userId, int offset, int pageSize) {
        String sql = "SELECT * FROM content WHERE user_id = ? ORDER BY content_id DESC LIMIT ? OFFSET ?";
        return jdbcTemplate.query(sql, rowMapper, userId, pageSize, offset);
    }

    // --- 21. 获取内容总数 ---
    public int countAll() {
        String sql = "SELECT COUNT(*) FROM content";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class);
        return count != null ? count : 0;
    }

    // --- 22. 按状态统计数量 ---
    public int countByStatus(String status) {
        String sql = "SELECT COUNT(*) FROM content WHERE status = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, status);
        return count != null ? count : 0;
    }

    // --- 23. 按用户统计数量 ---
    public int countByUserId(Long userId) {
        String sql = "SELECT COUNT(*) FROM content WHERE user_id = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, userId);
        return count != null ? count : 0;
    }

    // --- 24. 获取待审核内容数量（管理员用） ---
    public int countPending() {
        String sql = "SELECT COUNT(*) FROM content WHERE status = '待审核'";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class);
        return count != null ? count : 0;
    }

    // --- 25. 获取已发布内容数量 ---
    public int countPublished() {
        String sql = "SELECT COUNT(*) FROM content WHERE status = '已发布'";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class);
        return count != null ? count : 0;
    }

    // --- 26. 获取用户的内容统计信息 ---
    public Map<String, Object> getUserContentStats(Long userId) {
        Map<String, Object> stats = new HashMap<>();

        // 查询用户的所有内容
        List<Content> contentList = findByUserId(userId);

        // 统计各种状态
        long draftCount = contentList.stream()
                .filter(c -> "草稿".equals(c.getStatus()))
                .count();

        long pendingCount = contentList.stream()
                .filter(c -> "待审核".equals(c.getStatus()))
                .count();

        long publishedCount = contentList.stream()
                .filter(c -> "已发布".equals(c.getStatus()))
                .count();

        // 总浏览量
        int totalViews = contentList.stream()
                .mapToInt(c -> c.getViews() != null ? c.getViews() : 0)
                .sum();

        stats.put("total", contentList.size());
        stats.put("draftCount", draftCount);
        stats.put("pendingCount", pendingCount);
        stats.put("publishedCount", publishedCount);
        stats.put("totalViews", totalViews);

        return stats;
    }

    //=======================kuang===========
    //    获取审核内容信息

    public List<ContentUser_view> getPendingContent() {
        String sql = "SELECT * FROM content_pending_view";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(ContentUser_view.class));
    }

}