package com.dbex.LifeSkillSystem.service;

import com.dbex.LifeSkillSystem.Dao.UsersDao;
import com.dbex.LifeSkillSystem.entity.Users;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.redis.core.RedisTemplate;
import java.util.concurrent.TimeUnit;
import java.util.Map;
import java.util.HashMap;

@Service
public class UsersService {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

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

        boolean success = usersDao.insert(user) > 0;
        if (success) {
            clearUserCache(user.getUserId(), user.getUsername());
        }
        return success;
    }

    /**
     * 获取用户详情 - 通过用户名
     */
    public Users getUserInfo(String username) {
        if (username == null || username.isEmpty()) return null;
        String key = "user:info:username:" + username;
        Users user = (Users) redisTemplate.opsForValue().get(key);
        if (user != null) {
            if (Long.valueOf(-1L).equals(user.getUserId())) {
                return null;
            }
            return user;
        }

        // 互斥锁防止缓存击穿
        String lockKey = "lock:user:username:" + username;
        int maxRetries = 10;
        int retryCount = 0;
        while (retryCount < maxRetries) {
            user = (Users) redisTemplate.opsForValue().get(key);
            if (user != null) {
                if (Long.valueOf(-1L).equals(user.getUserId())) {
                    return null;
                }
                return user;
            }

            Boolean acquired = redisTemplate.opsForValue().setIfAbsent(lockKey, "1", 5, TimeUnit.SECONDS);
            if (Boolean.TRUE.equals(acquired)) {
                try {
                    // Double-Check
                    user = (Users) redisTemplate.opsForValue().get(key);
                    if (user != null) {
                        if (Long.valueOf(-1L).equals(user.getUserId())) {
                            return null;
                        }
                        return user;
                    }

                    user = usersDao.findByUsername(username);
                    if (user != null) {
                        int randomSeconds = 3600 + java.util.concurrent.ThreadLocalRandom.current().nextInt(601);
                        redisTemplate.opsForValue().set(key, user, randomSeconds, TimeUnit.SECONDS);
                        redisTemplate.opsForValue().set("user:info:id:" + user.getUserId(), user, randomSeconds, TimeUnit.SECONDS);
                    } else {
                        // 缓存空值防止缓存穿透，TTL为5分钟
                        Users nullUser = new Users();
                        nullUser.setUserId(-1L);
                        nullUser.setUsername("null_placeholder");
                        int randomSeconds = 300 + java.util.concurrent.ThreadLocalRandom.current().nextInt(61);
                        redisTemplate.opsForValue().set(key, nullUser, randomSeconds, TimeUnit.SECONDS);
                    }
                    return user;
                } finally {
                    // 释放锁
                    redisTemplate.delete(lockKey);
                }
            } else {
                // 获取锁失败，等待并重试
                try {
                    TimeUnit.MILLISECONDS.sleep(50);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
                retryCount++;
            }
        }
        return usersDao.findByUsername(username); // 兜底
    }

    /**
     * 获取用户详情 - 通过用户ID
     */
    public Users getUserById(Long userId) {
        if (userId == null) return null;
        String key = "user:info:id:" + userId;
        Users user = (Users) redisTemplate.opsForValue().get(key);
        if (user != null) {
            if (Long.valueOf(-1L).equals(user.getUserId())) {
                return null;
            }
            return user;
        }

        // 互斥锁防止缓存击穿
        String lockKey = "lock:user:id:" + userId;
        int maxRetries = 10;
        int retryCount = 0;
        while (retryCount < maxRetries) {
            user = (Users) redisTemplate.opsForValue().get(key);
            if (user != null) {
                if (Long.valueOf(-1L).equals(user.getUserId())) {
                    return null;
                }
                return user;
            }

            Boolean acquired = redisTemplate.opsForValue().setIfAbsent(lockKey, "1", 5, TimeUnit.SECONDS);
            if (Boolean.TRUE.equals(acquired)) {
                try {
                    // Double-Check
                    user = (Users) redisTemplate.opsForValue().get(key);
                    if (user != null) {
                        if (Long.valueOf(-1L).equals(user.getUserId())) {
                            return null;
                        }
                        return user;
                    }

                    user = usersDao.findById(userId);
                    if (user != null) {
                        int randomSeconds = 3600 + java.util.concurrent.ThreadLocalRandom.current().nextInt(601);
                        redisTemplate.opsForValue().set(key, user, randomSeconds, TimeUnit.SECONDS);
                        redisTemplate.opsForValue().set("user:info:username:" + user.getUsername(), user, randomSeconds, TimeUnit.SECONDS);
                    } else {
                        // 缓存空值防止缓存穿透，TTL为5分钟
                        Users nullUser = new Users();
                        nullUser.setUserId(-1L);
                        nullUser.setUsername("null_placeholder");
                        int randomSeconds = 300 + java.util.concurrent.ThreadLocalRandom.current().nextInt(61);
                        redisTemplate.opsForValue().set(key, nullUser, randomSeconds, TimeUnit.SECONDS);
                    }
                    return user;
                } finally {
                    // 释放锁
                    redisTemplate.delete(lockKey);
                }
            } else {
                // 获取锁失败，等待并重试
                try {
                    TimeUnit.MILLISECONDS.sleep(50);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
                retryCount++;
            }
        }
        return usersDao.findById(userId); // 兜底
    }

    /**
     * 获取用户主页信息
     */
    public Map<String, Object> getUserProfile(Long userId) {
        if (userId == null) return null;
        String key = "user:profile:" + userId;
        Map<String, Object> profile = (Map<String, Object>) redisTemplate.opsForValue().get(key);
        if (profile != null) {
            if (profile.containsKey("isNullPlaceholder")) {
                return null;
            }
            return profile;
        }

        // 互斥锁防止缓存击穿
        String lockKey = "lock:user:profile:" + userId;
        int maxRetries = 10;
        int retryCount = 0;
        while (retryCount < maxRetries) {
            profile = (Map<String, Object>) redisTemplate.opsForValue().get(key);
            if (profile != null) {
                if (profile.containsKey("isNullPlaceholder")) {
                    return null;
                }
                return profile;
            }

            Boolean acquired = redisTemplate.opsForValue().setIfAbsent(lockKey, "1", 5, TimeUnit.SECONDS);
            if (Boolean.TRUE.equals(acquired)) {
                try {
                    // Double-Check
                    profile = (Map<String, Object>) redisTemplate.opsForValue().get(key);
                    if (profile != null) {
                        if (profile.containsKey("isNullPlaceholder")) {
                            return null;
                        }
                        return profile;
                    }

                    Users user = getUserById(userId); // 会自动使用上面实现的缓存与锁
                    if (user != null) {
                        profile = new HashMap<>();
                        profile.put("userId", user.getUserId());
                        profile.put("username", user.getUsername());
                        profile.put("email", user.getEmail());
                        profile.put("role", user.getRole());
                        profile.put("accountStatus", user.getAccountStatus());
                        profile.put("registerTime", user.getRegisterTime());
                        int randomSeconds = 3600 + java.util.concurrent.ThreadLocalRandom.current().nextInt(601);
                        redisTemplate.opsForValue().set(key, profile, randomSeconds, TimeUnit.SECONDS);
                    } else {
                        // 缓存空Map防止缓存穿透，TTL为5分钟
                        profile = new HashMap<>();
                        profile.put("isNullPlaceholder", true);
                        int randomSeconds = 300 + java.util.concurrent.ThreadLocalRandom.current().nextInt(61);
                        redisTemplate.opsForValue().set(key, profile, randomSeconds, TimeUnit.SECONDS);
                        return null;
                    }
                    return profile;
                } finally {
                    // 释放锁
                    redisTemplate.delete(lockKey);
                }
            } else {
                // 获取锁失败，等待并重试
                try {
                    TimeUnit.MILLISECONDS.sleep(50);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
                retryCount++;
            }
        }

        // 兜底直接构建
        Users user = getUserById(userId);
        if (user != null) {
            profile = new HashMap<>();
            profile.put("userId", user.getUserId());
            profile.put("username", user.getUsername());
            profile.put("email", user.getEmail());
            profile.put("role", user.getRole());
            profile.put("accountStatus", user.getAccountStatus());
            profile.put("registerTime", user.getRegisterTime());
            return profile;
        }
        return null;
    }

    /**
     * 辅助清理用户缓存
     */
    private void clearUserCache(Long userId, String username) {
        try {
            if (userId != null) {
                redisTemplate.delete("user:info:id:" + userId);
                redisTemplate.delete("user:profile:" + userId);
            }
            if (username != null && !username.isEmpty()) {
                redisTemplate.delete("user:info:username:" + username);
            }
            System.out.println("已清除用户缓存: id=" + userId + ", username=" + username);
        } catch (Exception e) {
            System.err.println("清除用户缓存失败: " + e.getMessage());
        }
    }

    /**
     * 修改用户信息（完整信息）
     */
    public boolean updateUserInfo(Users user) {
        boolean success = usersDao.update(user) > 0;
        if (success) {
            clearUserCache(user.getUserId(), user.getUsername());
        }
        return success;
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
        boolean success = usersDao.updatePassword(username, passwordEncoder.encode(newPassword));
        if (success) {
            clearUserCache(user.getUserId(), username);
        }
        return success;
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
        Users user = usersDao.findById(userId);
        boolean success = usersDao.updateStatus(userId, status) > 0;
        if (success && user != null) {
            clearUserCache(userId, user.getUsername());
        }
        return success;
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
        Users user = usersDao.findById(userId);
        boolean success = usersDao.delete(userId) > 0;
        if (success && user != null) {
            clearUserCache(userId, user.getUsername());
            try {
                redisTemplate.delete("user:stats:" + userId);
            } catch (Exception e) {
                System.err.println("清除删除用户的统计缓存失败: " + e.getMessage());
            }
        }
        return success;
    }
}