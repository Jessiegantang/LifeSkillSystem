package com.dbex.LifeSkillSystem.service;

import com.dbex.LifeSkillSystem.Dao.UsersDao;
import com.dbex.LifeSkillSystem.entity.Users;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class UsersService {

    @Autowired
    private UsersDao usersDao;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    /**
     * 用户登录 - 方式1：先查用户名，再比对密码（更灵活，可以添加状态检查）
     * @return 登录成功返回 User 对象，失败返回 null
     */
    public Users login(String username, String password) {
        Users user = usersDao.findByUsername(username);
        // BCrypt密码比对
        if (user != null && passwordEncoder.matches(password, user.getPassword())) {
            // 检查账号状态，如果是被封禁 'banned'，可以根据需求拦截
            if ("banned".equals(user.getAccountStatus())) {
                throw new RuntimeException("该账号已被封禁");
            }
            return user;
        }
        return null;
    }

    /**
     * 用户登录 - 方式2：直接通过用户名和密码查询（更直接）
     */
    public Users loginDirect(String username, String password) {
        Users user = usersDao.findByUsername(username);
        if (user != null && passwordEncoder.matches(password, user.getPassword())) {
            if ("banned".equals(user.getAccountStatus())) {
                throw new RuntimeException("该账号已被封禁");
            }
            return user;
        }
        return null;
    }

    /**
     * 用户注册
     */
    public boolean register(Users user) {
        // 1. 检查用户名是否存在
        if (usersDao.existsByUsername(user.getUsername())) {
            return false; // 用户名已存在
        }

        // 2. 设置默认值
        if (user.getRegisterTime() == null) {
            user.setRegisterTime(LocalDateTime.now());
        }
        if (user.getAccountStatus() == null) {
            user.setAccountStatus("normal");
        }
        if (user.getRole() == null) {
            user.setRole("author");
        }

        // BCrypt加密密码
        if (user.getPassword() != null) {
            user.setPassword(passwordEncoder.encode(user.getPassword()));
        }

        return usersDao.insert(user) > 0;
    }

    /**
     * 获取用户详情 - 通过用户名
     */
    public Users getUserInfo(String username) {
        return usersDao.findByUsername(username);
    }

    /**
     * 获取用户详情 - 通过用户ID
     */
    public Users getUserById(Long userId) {
        return usersDao.findById(userId);
    }

    /**
     * 修改用户信息（完整信息）
     */
    public boolean updateUserInfo(Users user) {
        return usersDao.update(user) > 0;
    }

    /**
     * 修改密码 - 修复版本，统一使用 login 方法验证原密码
     */
    public boolean changePassword(String username, String oldPassword, String newPassword) {
        // 1. 使用 login 方法验证原密码（与登录时使用同样的验证逻辑）
        Users user = this.login(username, oldPassword);
        if (user == null) {
            return false;
        }

        // 2. 更新密码
        return usersDao.updatePassword(username, passwordEncoder.encode(newPassword));
    }

    /**
     * 管理员获取所有用户
     */
    public List<Users> getAllUsers() {
        return usersDao.findAll();
    }

    /**
     * 管理员封禁/解封用户
     */
    public boolean changeUserStatus(Long userId, String status) {
        return usersDao.updateStatus(userId, status) > 0;
    }

    /**
     * 检查用户名是否存在
     */
    public boolean isUsernameExists(String username) {
        return usersDao.existsByUsername(username);
    }

    /**
     * 删除用户
     */
    public boolean deleteUser(Long userId) {
        return usersDao.delete(userId) > 0;
    }
}