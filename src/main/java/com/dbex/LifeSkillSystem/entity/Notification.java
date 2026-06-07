package com.dbex.LifeSkillSystem.entity;

import java.util.Date;

public class Notification {
    private Long notificationId;   // notification_id
    private Long userId;           // user_id
    private Long contentId;        // content_id
    private String type;           // type
    private String title;          // title
    private String message;        // message
    private Integer isRead;        // is_read: 0-unread, 1-read
    private Date createTime;       // create_time

    public Notification() {
    }

    public Notification(Long notificationId, Long userId, Long contentId, String type,
                        String title, String message, Integer isRead, Date createTime) {
        this.notificationId = notificationId;
        this.userId = userId;
        this.contentId = contentId;
        this.type = type;
        this.title = title;
        this.message = message;
        this.isRead = isRead;
        this.createTime = createTime;
    }

    public Long getNotificationId() {
        return notificationId;
    }

    public void setNotificationId(Long notificationId) {
        this.notificationId = notificationId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getContentId() {
        return contentId;
    }

    public void setContentId(Long contentId) {
        this.contentId = contentId;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Integer getIsRead() {
        return isRead;
    }

    public void setIsRead(Integer isRead) {
        this.isRead = isRead;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    @Override
    public String toString() {
        return "Notification{" +
                "notificationId=" + notificationId +
                ", userId=" + userId +
                ", title='" + title + '\'' +
                ", isRead=" + isRead +
                '}';
    }
}
