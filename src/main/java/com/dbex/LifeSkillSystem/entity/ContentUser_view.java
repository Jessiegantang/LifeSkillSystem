package com.dbex.LifeSkillSystem.entity;


import java.time.LocalDateTime;

public class ContentUser_view {
    private Long contentId;
    private String title;
    private String body;
    private String category;
    private String username;
    private int views;
    private Long userId;
    private String status;
    private LocalDateTime review_time;

    public ContentUser_view(Long contentId, String title, String body, String category, String username, int views, Long userId, String status, LocalDateTime review_time) {
        this.contentId = contentId;
        this.title = title;
        this.body = body;
        this.category = category;
        this.username = username;
        this.views = views;
        this.userId = userId;
        this.status = status;
        this.review_time = review_time;

    }
    public LocalDateTime getReview_time() {
        return review_time;
    }
    public void setReview_time(LocalDateTime review_time) {
        this.review_time = review_time;
    }
    public ContentUser_view() {
    }
    public String getStatus() {
        return status;
    }
    public void setStatus(String status) {
        this.status = status;
    }
    public Long getContentId() {
        return contentId;
    }

    public void setContentId(Long contentId) {
        this.contentId = contentId;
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

    public String getUsername() {
        return username;
    }

    public void setUsername(String userName) {
        this.username = userName;
    }

    public int getViews() {
        return views;
    }

    public void setViews(int views) {
        this.views = views;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }
}
