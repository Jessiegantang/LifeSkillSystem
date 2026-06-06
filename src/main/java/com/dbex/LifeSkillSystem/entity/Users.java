package com.dbex.LifeSkillSystem.entity;

import java.time.LocalDateTime;

public class Users {
    private Long userId;           // user_id
    private String username;       // username
    private String password;       // password
    private String email;          // email
    private LocalDateTime registerTime; // register_time
    private String role;           // role: 'author', 'creator', 'admin'
    private String accountStatus;  // account_status: 'normal', 'restricted', 'banned'

    // 可选字段，根据数据库表结构决定是否保留
    private String avatar;         // avatar（可选）
    private Long contentId;        // content_id（可选）

    public Users() {
    }

    // 构造函数（包含所有字段）
    public Users(Long userId, String username, String password,
                 String email, LocalDateTime registerTime, String role,
                 String accountStatus, String avatar, Long contentId) {
        this.userId = userId;
        this.username = username;
        this.password = password;
        this.email = email;
        this.registerTime = registerTime;
        this.role = role;
        this.accountStatus = accountStatus;
        this.avatar = avatar;
        this.contentId = contentId;
    }

    // Getters and Setters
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

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public LocalDateTime getRegisterTime() {
        return registerTime;
    }

    public void setRegisterTime(LocalDateTime registerTime) {
        this.registerTime = registerTime;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getAccountStatus() {
        return accountStatus;
    }

    public void setAccountStatus(String accountStatus) {
        this.accountStatus = accountStatus;
    }

    // 可选字段的getter/setter
    public String getAvatar() {
        return avatar;
    }

    public void setAvatar(String avatar) {
        this.avatar = avatar;
    }

    public Long getContentId() {
        return contentId;
    }

    public void setContentId(Long contentId) {
        this.contentId = contentId;
    }

    @Override
    public String toString() {
        return "User{" +
                "userId=" + userId +
                ", username='" + username + '\'' +
                ", email='" + email + '\'' +
                ", role='" + role + '\'' +
                ", accountStatus='" + accountStatus + '\'' +
                '}';
    }
}