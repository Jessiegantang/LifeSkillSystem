package com.dbex.LifeSkillSystem.Dao;

import com.dbex.LifeSkillSystem.entity.Notification;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class NotificationDao {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private final RowMapper<Notification> rowMapper = new BeanPropertyRowMapper<>(Notification.class);

    public int insert(Notification notification) {
        String sql = "INSERT INTO notification(user_id, content_id, type, title, message, is_read, create_time) " +
                     "VALUES(?, ?, ?, ?, ?, ?, NOW())";
        return jdbcTemplate.update(sql,
                notification.getUserId(),
                notification.getContentId(),
                notification.getType(),
                notification.getTitle(),
                notification.getMessage(),
                notification.getIsRead() == null ? 0 : notification.getIsRead());
    }

    public List<Notification> findByUserId(Long userId) {
        String sql = "SELECT * FROM notification WHERE user_id = ? ORDER BY notification_id DESC";
        return jdbcTemplate.query(sql, rowMapper, userId);
    }

    public List<Notification> findByUserIdPaged(Long userId, int limit, int offset) {
        String sql = "SELECT * FROM notification WHERE user_id = ? ORDER BY notification_id DESC LIMIT ? OFFSET ?";
        return jdbcTemplate.query(sql, rowMapper, userId, limit, offset);
    }

    public int countByUserId(Long userId) {
        String sql = "SELECT COUNT(*) FROM notification WHERE user_id = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, userId);
        return count != null ? count : 0;
    }

    public List<Notification> findUnreadByUserId(Long userId) {
        String sql = "SELECT * FROM notification WHERE user_id = ? AND is_read = 0 ORDER BY notification_id DESC";
        return jdbcTemplate.query(sql, rowMapper, userId);
    }

    public int updateReadStatus(Long notificationId, Long userId, Integer isRead) {
        String sql = "UPDATE notification SET is_read = ? WHERE notification_id = ? AND user_id = ?";
        return jdbcTemplate.update(sql, isRead, notificationId, userId);
    }

    public int updateAllReadStatus(Long userId) {
        String sql = "UPDATE notification SET is_read = 1 WHERE user_id = ? AND is_read = 0";
        return jdbcTemplate.update(sql, userId);
    }

    public int countUnreadByUserId(Long userId) {
        String sql = "SELECT COUNT(*) FROM notification WHERE user_id = ? AND is_read = 0";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, userId);
        return count != null ? count : 0;
    }
}
