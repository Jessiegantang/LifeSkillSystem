package com.dbex.LifeSkillSystem.entity;

import java.time.LocalDateTime;

public class CreatorApplication {
    private Long applicationId;    // application_id
    private Long userId;           // user_id
    private String type;           // type: '美食达人', '出行专家', '生活高手'
    private String status;         // status: '待审核', '已通过', '已拒绝'
    private LocalDateTime applyTime; // apply_time (从存储过程看有这个字段)

    public CreatorApplication() {
    }

    public CreatorApplication(Long applicationId, Long userId, String type,
                              String status, LocalDateTime applyTime) {
        this.applicationId = applicationId;
        this.userId = userId;
        this.type = type;
        this.status = status;
        this.applyTime = applyTime;
    }

    // Getter和Setter
    public Long getApplicationId() {
        return applicationId;
    }

    public void setApplicationId(Long applicationId) {
        this.applicationId = applicationId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getApplyTime() {
        return applyTime;
    }

    public void setApplyTime(LocalDateTime applyTime) {
        this.applyTime = applyTime;
    }

    @Override
    public String toString() {
        return "CreatorApplication{" +
                "applicationId=" + applicationId +
                ", userId=" + userId +
                ", type='" + type + '\'' +
                ", status='" + status + '\'' +
                '}';
    }
}