// src/main/java/com/dbex/LifeSkillSystem/entity/ContentDetailView.java
package com.dbex.LifeSkillSystem.entity;

/**
 * 内容详情实体类
 * 对应视图：v_content_published
 */
public class ContentDetailView {
    private Integer contentId;      // 内容ID
    private String title;        // 标题
    private String category;     // 分类
    private Integer views;       // 浏览量
    private String body;         // 正文内容
    private Long userId;         // 用户ID
    private String username;     // 用户名
    private String status;       // 状态

    // 构造方法
    public ContentDetailView() {}

    public ContentDetailView(Integer contentId, String title, String category,
                         Integer views, String body, Long userId,
                         String username, String status) {
        this.contentId = contentId;
        this.title = title;
        this.category = category;
        this.views = views;
        this.body = body;
        this.userId = userId;
        this.username = username;
        this.status = status;
    }

    // Getter和Setter
    public Integer getContentId() { return contentId; }
    public void setContentId(Integer contentId) { this.contentId = contentId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public Integer getViews() { return views; }
    public void setViews(Integer views) { this.views = views; }

    public String getBody() { return body; }
    public void setBody(String body) { this.body = body; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    @Override
    public String toString() {
        return "ContentDetail{" +
                "contentId=" + contentId +
                ", title='" + title + '\'' +
                ", category='" + category + '\'' +
                ", views=" + views +
                ", body='" + (body != null ? body.length() : 0) + "字符" + '\'' +
                ", userId=" + userId +
                ", username='" + username + '\'' +
                ", status='" + status + '\'' +
                '}';
    }
}