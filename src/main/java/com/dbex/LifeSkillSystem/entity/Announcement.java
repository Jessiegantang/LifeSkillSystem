package com.dbex.LifeSkillSystem.entity;

public class Announcement {
    private Long announcementId;   // announcement_id
    private String type;           // type: '系统公告', '活动通知', '维护通知'
    private String title;          // title
    private String body;           // body
    private Integer views;         // views
    private String status;         // status: '发布中', '已下架'

    public Announcement() {
    }

    public Announcement(Long announcementId, String type, String title,
                        String body, Integer views, String status) {
        this.announcementId = announcementId;
        this.type = type;
        this.title = title;
        this.body = body;
        this.views = views;
        this.status = status;
    }

    // Getter和Setter
    public Long getAnnouncementId() {
        return announcementId;
    }

    public void setAnnouncementId(Long announcementId) {
        this.announcementId = announcementId;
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

    public String getBody() {
        return body;
    }

    public void setBody(String body) {
        this.body = body;
    }

    public Integer getViews() {
        return views;
    }

    public void setViews(Integer views) {
        this.views = views;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "Announcement{" +
                "announcementId=" + announcementId +
                ", type='" + type + '\'' +
                ", title='" + title + '\'' +
                ", views=" + views +
                ", status='" + status + '\'' +
                '}';
    }
}