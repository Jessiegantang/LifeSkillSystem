// src/main/java/com/dbex/LifeSkillSystem/entity/view/SkillSearchView.java
package com.dbex.LifeSkillSystem.entity;

import java.time.LocalDateTime;

/**
 * 搜索视图实体类
 * 对应数据库视图：v_skill_search
 *
 * 视图字段说明：
 * - content_id: 内容ID
 * - title: 内容标题
 * - category: 内容分类
 * - preview: 正文前200字符预览
 * - views: 浏览量
 * - user_id: 用户ID
 * - username: 用户名
 * - content_length: 正文总长度
 */
public class SkillSearchView {

    // ========== 字段定义（与视图完全对应） ==========

    private Long contentId;         // content_id - BIGINT
    private String title;           // title - VARCHAR(255)
    private String category;        // category - VARCHAR(20)
    private String preview;         // preview - TEXT（前200字符）
    private Integer views;          // views - INT
    private Long userId;            // user_id - BIGINT
    private String username;        // username - VARCHAR(20)
    private Integer contentLength;  // content_length - INT
    private LocalDateTime review_time;

    // ========== 构造方法 ==========

    /**
     * 无参构造方法（必须）
     */
    public SkillSearchView() {
    }

    /**
     * 全参构造方法
     */
    public SkillSearchView(Long contentId, String title, String category,
                           String preview, Integer views, Long userId,
                           String username,Integer contentLength,LocalDateTime review_time) {
        this.contentId = contentId;
        this.title = title;
        this.category = category;
        this.preview = preview;
        this.views = views;
        this.userId = userId;
        this.username = username;
        this.contentLength = contentLength;
        this.review_time = review_time;
    }

    // ========== Getter和Setter方法 ==========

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

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getPreview() {
        return preview;
    }

    public void setPreview(String preview) {
        this.preview = preview;
    }

    public Integer getViews() {
        return views;
    }

    public void setViews(Integer views) {
        this.views = views;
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


    public Integer getContentLength() {
        return contentLength;
    }

    public void setContentLength(Integer contentLength) {
        this.contentLength = contentLength;
    }
    public LocalDateTime getReviewTime() {
        return review_time;
    }

    public void setReviewTime(LocalDateTime review_time) {
        this.review_time = review_time;
    }

    // ========== 业务方法（方便使用） ==========

    /**
     * 获取格式化后的预览文本
     * 如果预览被截断，添加"..."提示
     */
    public String getFormattedPreview() {
        if (preview == null) {
            return "";
        }

        // 如果内容长度超过200字符，添加省略号
        if (contentLength != null && contentLength > 200) {
            // 移除可能的不完整HTML标签
            String cleanPreview = preview
                    .replaceAll("<[^>]*$", "")  // 移除尾部不完整标签
                    .trim();

            // 确保以完整句子或单词结束
            if (cleanPreview.length() > 150) {
                // 查找最后一个句号、问号或感叹号
                int lastSentenceEnd = Math.max(
                        Math.max(cleanPreview.lastIndexOf('。'), cleanPreview.lastIndexOf('.')),
                        Math.max(cleanPreview.lastIndexOf('？'), cleanPreview.lastIndexOf('?'))
                );

                if (lastSentenceEnd > 100) {
                    return cleanPreview.substring(0, lastSentenceEnd + 1) + "...";
                }
            }

            return cleanPreview + "...";
        }

        return preview;
    }



    /**
     * 检查内容是否完整（内容长度是否小于500字符）
     */
    public boolean isShortContent() {
        return contentLength != null && contentLength < 500;
    }



    // ========== 重写方法 ==========

    @Override
    public String toString() {
        return "SkillSearchView{" +
                "contentId=" + contentId +
                ", title='" + title + '\'' +
                ", category='" + category + '\'' +
                ", preview='" + preview + '\'' +
                ", views=" + views +
                ", userId=" + userId +
                ", username='" + username + '\'' +
                ", contentLength=" + contentLength +
                ",review_time="+ review_time+
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        SkillSearchView that = (SkillSearchView) o;

        return contentId != null ? contentId.equals(that.contentId) : that.contentId == null;
    }

    @Override
    public int hashCode() {
        return contentId != null ? contentId.hashCode() : 0;
    }
}
