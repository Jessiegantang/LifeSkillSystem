package com.dbex.LifeSkillSystem.entity;

import java.time.LocalDateTime;

public class Admin {
    private Long adminId;           // admin_id
    private String adminName;       // admin_name
    private String password;        // password
    private String phone;           // phone
    private String email;          // email
    private LocalDateTime lastLogin; // last_login (注意：SQL中没这个字段，但触发器中有)

    // 无参构造函数
    public Admin() {
    }

    // 全参构造函数
    public Admin(Long adminId, String adminName, String password, String phone,
                 String email, LocalDateTime lastLogin) {
        this.adminId = adminId;
        this.adminName = adminName;
        this.password = password;
        this.phone = phone;
        this.email = email;
        this.lastLogin = lastLogin;
    }

    // Getter和Setter
    public Long getAdminId() {
        return adminId;
    }

    public void setAdminId(Long adminId) {
        this.adminId = adminId;
    }

    public String getAdminName() {
        return adminName;
    }

    public void setAdminName(String adminName) {
        this.adminName = adminName;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public LocalDateTime getLastLogin() {
        return lastLogin;
    }

    public void setLastLogin(LocalDateTime lastLogin) {
        this.lastLogin = lastLogin;
    }

    @Override
    public String toString() {
        return "Admin{" +
                "adminId=" + adminId +
                ", adminName='" + adminName + '\'' +
                ", email='" + email + '\'' +
                '}';
    }
}