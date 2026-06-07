package com.dbex.LifeSkillSystem.service;

import com.dbex.LifeSkillSystem.Dao.AdminDao;
import com.dbex.LifeSkillSystem.entity.Admin;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class AdminService {

    @Autowired
    private AdminDao adminDao;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    // ========== 增 ==========
    @Transactional
    public Admin createAdmin(Admin admin) {
        // 检查管理员名是否已存在
        if (adminDao.countByAdminName(admin.getAdminName()) > 0) {
            throw new RuntimeException("管理员名称已存在");
        }

        // 检查邮箱是否已存在
        if (admin.getEmail() != null && adminDao.countByEmail(admin.getEmail()) > 0) {
            throw new RuntimeException("邮箱已被使用");
        }

        // 检查手机号是否已存在
        if (admin.getPhone() != null && adminDao.countByPhone(admin.getPhone()) > 0) {
            throw new RuntimeException("手机号已被使用");
        }

        // 设置默认值
        if (admin.getPassword() == null) {
            admin.setPassword("123456"); // 默认密码
        }

        // BCrypt加密密码
        admin.setPassword(passwordEncoder.encode(admin.getPassword()));

        adminDao.insert(admin);
        return admin;
    }

    // ========== 删 ==========
    @Transactional
    public boolean deleteAdmin(Long adminId) {
        int result = adminDao.deleteById(adminId);
        return result > 0;
    }

    // ========== 查 ==========
    public Admin getAdminById(Long adminId) {
        Admin admin = adminDao.findById(adminId);
        if (admin == null) {
            throw new RuntimeException("管理员不存在，ID: " + adminId);
        }
        return admin;
    }

    public List<Admin> getAllAdmins() {
        return adminDao.findAll();
    }

    public Admin getAdminByName(String adminName) {
        Admin admin = adminDao.findByAdminName(adminName);
        if (admin == null) {
            throw new RuntimeException("管理员不存在，名称: " + adminName);
        }
        return admin;
    }

    public Admin getAdminByEmail(String email) {
        Admin admin = adminDao.findByEmail(email);
        if (admin == null) {
            throw new RuntimeException("管理员不存在，邮箱: " + email);
        }
        return admin;
    }

    // ========== 改 ==========
    @Transactional
    public Admin updateAdmin(Long adminId, Admin adminUpdate) {
        // 获取现有管理员
        Admin existingAdmin = getAdminById(adminId);

        // 更新字段
        if (adminUpdate.getAdminName() != null && !adminUpdate.getAdminName().equals(existingAdmin.getAdminName())) {
            // 检查新名称是否被其他管理员使用
            if (adminDao.countByAdminName(adminUpdate.getAdminName()) > 0) {
                throw new RuntimeException("管理员名称已被使用");
            }
            existingAdmin.setAdminName(adminUpdate.getAdminName());
        }

        if (adminUpdate.getPassword() != null && !adminUpdate.getPassword().trim().isEmpty()) {
            existingAdmin.setPassword(passwordEncoder.encode(adminUpdate.getPassword()));
        }

        if (adminUpdate.getPhone() != null) {
            // 检查手机号是否被其他管理员使用
            if (adminDao.countByPhone(adminUpdate.getPhone()) > 0 &&
                    !adminUpdate.getPhone().equals(existingAdmin.getPhone())) {
                throw new RuntimeException("手机号已被使用");
            }
            existingAdmin.setPhone(adminUpdate.getPhone());
        }

        if (adminUpdate.getEmail() != null) {
            // 检查邮箱是否被其他管理员使用
            if (adminDao.countByEmail(adminUpdate.getEmail()) > 0 &&
                    !adminUpdate.getEmail().equals(existingAdmin.getEmail())) {
                throw new RuntimeException("邮箱已被使用");
            }
            existingAdmin.setEmail(adminUpdate.getEmail());
        }

        adminDao.update(existingAdmin);
        return existingAdmin;
    }

    // ========== 业务方法 ==========
    @Transactional
    public Admin login(String adminName, String password) {
        Admin admin = adminDao.findByAdminName(adminName);
        if (admin == null) {
            throw new RuntimeException("管理员不存在");
        }

        if (!passwordEncoder.matches(password, admin.getPassword())) {
            throw new RuntimeException("密码错误");
        }

        // 更新最后登录时间
        admin.setLastLogin(LocalDateTime.now());
        // adminDao.updateLastLogin(admin.getAdminId(), admin.getLastLogin().toString());

        return admin;
    }

    @Transactional
    public boolean changePassword(Long adminId, String oldPassword, String newPassword) {
        Admin admin = adminDao.findById(adminId);
        if (admin == null) {
            throw new RuntimeException("管理员不存在");
        }
        if (!passwordEncoder.matches(oldPassword, admin.getPassword())) {
            throw new RuntimeException("原密码错误");
        }
        admin.setPassword(passwordEncoder.encode(newPassword));
        int result = adminDao.update(admin);
        if (result == 0) {
            throw new RuntimeException("修改密码失败");
        }
        return true;
    }

    public boolean adminExists(String adminName) {
        return adminDao.countByAdminName(adminName) > 0;
    }

    public long getAdminCount() {
        return adminDao.countAll();
    }

    // 分页查询
//    public PageResult<Admin> getAdminsByPage(int page, int size) {
//        int offset = (page - 1) * size;
//        List<Admin> admins = adminDao.findAll(); // 简单实现，需要分页查询
//
//        // 手动分页（实际应该修改Dao支持分页）
//        int start = Math.min(offset, admins.size());
//        int end = Math.min(start + size, admins.size());
//        List<Admin> pageList = admins.subList(start, end);
//
//        return new PageResult<>(pageList, admins.size(), page, size);
//    }
}
