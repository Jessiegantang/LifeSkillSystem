package com.dbex.LifeSkillSystem.service;

import com.dbex.LifeSkillSystem.Dao.NotificationDao;
import com.dbex.LifeSkillSystem.entity.Notification;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NotificationService {

    @Autowired
    private NotificationDao notificationDao;

    public boolean createNotification(Notification notification) {
        if (notification.getIsRead() == null) {
            notification.setIsRead(0);
        }
        return notificationDao.insert(notification) > 0;
    }

    public List<Notification> getNotificationsByUserId(Long userId) {
        return notificationDao.findByUserId(userId);
    }

    public List<Notification> getNotificationsByUserIdPaged(Long userId, int page, int size) {
        int offset = (page - 1) * size;
        return notificationDao.findByUserIdPaged(userId, size, offset);
    }

    public int getTotalCount(Long userId) {
        return notificationDao.countByUserId(userId);
    }

    public List<Notification> getUnreadNotificationsByUserId(Long userId) {
        return notificationDao.findUnreadByUserId(userId);
    }

    public boolean markAsRead(Long notificationId, Long userId) {
        return notificationDao.updateReadStatus(notificationId, userId, 1) > 0;
    }

    public boolean markAllAsRead(Long userId) {
        return notificationDao.updateAllReadStatus(userId) > 0;
    }

    public int getUnreadCount(Long userId) {
        return notificationDao.countUnreadByUserId(userId);
    }
}
