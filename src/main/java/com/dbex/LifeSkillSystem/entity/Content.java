package com.dbex.LifeSkillSystem.entity;

import java.util.Date;

public class Content {
    private Long contentId;        // content_id
    private Long userId;           // user_id
    private String status;         // status
    private String title;          // title
    private String body;           // body
    private String category;       // category
    private Integer views;         // views
    private Long adminId;          // admin_id
    private Date reviewTime;       // review_time
    private String rejectReason;   // reject_reason

    public Content() {
    }

    public Content(Long contentId, Long userId, String status, String title,
                   String body, String category, Integer views, Long adminId,
                   Date reviewTime) {
        this.contentId = contentId;
        this.userId = userId;
        this.status = status;
        this.title = title;
        this.body = body;
        this.category = category;
        this.views = views;
        this.adminId = adminId;
        this.reviewTime = reviewTime;
    }

    // Getter和Setter
    public Long getContentId() {
        return contentId;
    }

    public void setContentId(Long contentId) {
        this.contentId = contentId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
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

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public Integer getViews() {
        return views;
    }

    public void setViews(Integer views) {
        this.views = views;
    }

    public Long getAdminId() {
        return adminId;
    }

    public void setAdminId(Long adminId) {
        this.adminId = adminId;
    }

    public Date getReviewTime() {
        return reviewTime;
    }

    public void setReviewTime(Date reviewTime) {
        this.reviewTime = reviewTime;
    }

    public String getRejectReason() {
        return rejectReason;
    }

    public void setRejectReason(String rejectReason) {
        this.rejectReason = rejectReason;
    }

    @Override
    public String toString() {
        return "Content{" +
                "contentId=" + contentId +
                ", title='" + title + '\'' +
                ", category='" + category + '\'' +
                ", status='" + status + '\'' +
                ", views=" + views +
                ", reviewTime=" + reviewTime +
                ", rejectReason='" + rejectReason + '\'' +
                '}';
    }
}