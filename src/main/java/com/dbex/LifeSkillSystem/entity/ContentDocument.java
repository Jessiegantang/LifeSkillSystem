package com.dbex.LifeSkillSystem.entity;

import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.Document;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;
import org.springframework.data.elasticsearch.annotations.DateFormat;

import java.util.Date;

@Document(indexName = "life_skill_content", createIndex = false)
public class ContentDocument {

    @Id
    private Long contentId;

    @Field(type = FieldType.Long)
    private Long userId;

    @Field(type = FieldType.Keyword)
    private String username;

    @Field(type = FieldType.Text, analyzer = "ik_max_word", searchAnalyzer = "ik_max_word")
    private String title;

    @Field(type = FieldType.Text, analyzer = "ik_max_word", searchAnalyzer = "ik_max_word")
    private String preview;

    @Field(type = FieldType.Keyword)
    private String category;

    @Field(type = FieldType.Integer)
    private Integer views;

    // index = false 表示该字段不建立索引，不参与搜索、排序、聚合，只保存在 _source 中用于渲染返回
    @Field(type = FieldType.Integer, index = false)
    private Integer contentLength;

    @Field(type = FieldType.Date, format = DateFormat.date_optional_time)
    private Date reviewTime;

    @Field(type = FieldType.Keyword)
    private String status;

    // --- 构造函数 ---
    public ContentDocument() {
    }

    public ContentDocument(Long contentId, Long userId, String username, String title, 
                           String preview, String category, Integer views, 
                           Integer contentLength, Date reviewTime, String status) {
        this.contentId = contentId;
        this.userId = userId;
        this.username = username;
        this.title = title;
        this.preview = preview;
        this.category = category;
        this.views = views;
        this.contentLength = contentLength;
        this.reviewTime = reviewTime;
        this.status = status;
    }

    // --- Getter 和 Setter ---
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

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getPreview() {
        return preview;
    }

    public void setPreview(String preview) {
        this.preview = preview;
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

    public Integer getContentLength() {
        return contentLength;
    }

    public void setContentLength(Integer contentLength) {
        this.contentLength = contentLength;
    }

    public Date getReviewTime() {
        return reviewTime;
    }

    public void setReviewTime(Date reviewTime) {
        this.reviewTime = reviewTime;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "ContentDocument{" +
                "contentId=" + contentId +
                ", userId=" + userId +
                ", username='" + username + '\'' +
                ", title='" + title + '\'' +
                ", category='" + category + '\'' +
                ", views=" + views +
                ", contentLength=" + contentLength +
                ", reviewTime=" + reviewTime +
                ", status='" + status + '\'' +
                '}';
    }
}
