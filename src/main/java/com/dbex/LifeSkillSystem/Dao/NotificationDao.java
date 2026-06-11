package com.dbex.LifeSkillSystem.Dao;

import com.dbex.LifeSkillSystem.entity.Notification;
import com.dbex.LifeSkillSystem.mapper.NotificationMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * NotificationDao — 通知数据访问层
 *
 * <p><b>重构说明（v2）</b>：已从 JdbcTemplate 迁移至 MyBatis Mapper 模式。
 * 本类保持原有 Bean 名称和方法签名不变，Service 层零修改。
 * 实际 SQL 执行委托给 {@link NotificationMapper}。
 */
@Repository
public class NotificationDao {

    @Autowired
    private NotificationMapper notificationMapper;

    public int insert(Notification notification) {
        // null 安全处理，防止 null 值入库导致字段限制报错，保持原 JdbcTemplate 降级逻辑一致
        if (notification.getIsRead() == null) {
            notification.setIsRead(0);
        }
        return notificationMapper.insert(notification);
    }

    public List<Notification> findByUserId(Long userId) {
        return notificationMapper.findByUserId(userId);
    }

    public List<Notification> findByUserIdPaged(Long userId, int limit, int offset) {
        return notificationMapper.findByUserIdPaged(userId, limit, offset);
    }

    public int countByUserId(Long userId) {
        return notificationMapper.countByUserId(userId);
    }

    public List<Notification> findUnreadByUserId(Long userId) {
        return notificationMapper.findUnreadByUserId(userId);
    }

    public int updateReadStatus(Long notificationId, Long userId, Integer isRead) {
        return notificationMapper.updateReadStatus(notificationId, userId, isRead);
    }

    public int updateAllReadStatus(Long userId) {
        return notificationMapper.updateAllReadStatus(userId);
    }

    public int countUnreadByUserId(Long userId) {
        return notificationMapper.countUnreadByUserId(userId);
    }
}
