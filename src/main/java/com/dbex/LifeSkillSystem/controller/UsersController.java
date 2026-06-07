package com.dbex.LifeSkillSystem.controller;

import com.dbex.LifeSkillSystem.entity.Users;
import com.dbex.LifeSkillSystem.service.UsersService;
import com.dbex.LifeSkillSystem.security.JwtUtils;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Controller
public class UsersController {

    @Autowired
    private UsersService userService;

    @Autowired
    private JwtUtils jwtUtils;

    // ========== 页面路由 ==========


    /**
     * 登录页面
     */
    @GetMapping("/login")
    public String loginPage(HttpServletResponse response) {
        System.out.println("👉 正在尝试跳转登录页...");
        Cookie cookie = new Cookie("token", null);
        cookie.setPath("/");
        cookie.setMaxAge(0);
        response.addCookie(cookie);
        return "login";
    }

    /**
     * 注册页面
     */
    @GetMapping("/register")
    public String registerPage() {
        return "register";
    }

    /**
     * 个人资料页面
     */
    @GetMapping("/profile")
    public String profilePage(Model model) {
        return "profile";
    }

    // ========== API 接口 ==========

    /**
     * 用户登录 API - 使用更灵活的方式
     */
    @PostMapping("/api/login")
    @ResponseBody
    public Map<String, Object> login(@RequestBody Map<String, String> loginData, HttpServletResponse response) {
        Map<String, Object> responseMap = new HashMap<>();

        String username = loginData.get("username");
        String password = loginData.get("password");

        if (username == null || password == null ||
                username.trim().isEmpty() || password.trim().isEmpty()) {
            responseMap.put("success", false);
            responseMap.put("message", "用户名和密码不能为空");
            return responseMap;
        }

        try {
            Users user = userService.login(username, password);

            if (user != null) {
                // 生成token：格式为 token-userId-timestamp-random
                String token = generateToken(user);

                // Set token cookie
                Cookie cookie = new Cookie("token", token);
                cookie.setPath("/");
                cookie.setMaxAge(86400); // 1 day
                response.addCookie(cookie);

                Map<String, Object> data = new HashMap<>();
                data.put("token", token);
                data.put("userId", user.getUserId());
                data.put("username", user.getUsername());
                data.put("email", user.getEmail());
                data.put("role", user.getRole());

                responseMap.put("success", true);
                responseMap.put("message", "登录成功");
                responseMap.put("data", data);
            } else {
                responseMap.put("success", false);
                responseMap.put("message", "用户名或密码错误");
            }
        } catch (RuntimeException e) {
            responseMap.put("success", false);
            responseMap.put("message", e.getMessage());
        }

        return responseMap;
    }

    /**
     * 用户注册 API
     */
    @PostMapping("/api/register")
    @ResponseBody
    public Map<String, Object> register(@RequestBody Map<String, String> registerData) {
        Map<String, Object> response = new HashMap<>();

        String username = registerData.get("username");
        String password = registerData.get("password");
        String email = registerData.get("email");
        String confirmPassword = registerData.get("confirmPassword");

        // 验证逻辑
        if (username == null || username.trim().isEmpty()) {
            response.put("success", false);
            response.put("message", "用户名不能为空");
            return response;
        }

        if (password == null || password.trim().isEmpty()) {
            response.put("success", false);
            response.put("message", "密码不能为空");
            return response;
        }

        if (email == null || email.trim().isEmpty()) {
            response.put("success", false);
            response.put("message", "邮箱不能为空");
            return response;
        }

        if (!password.equals(confirmPassword)) {
            response.put("success", false);
            response.put("message", "两次输入的密码不一致");
            return response;
        }

        if (password.length() < 6) {
            response.put("success", false);
            response.put("message", "密码长度不能少于6位");
            return response;
        }

        Users user = new Users();
        user.setUsername(username.trim());
        user.setPassword(password);
        user.setEmail(email.trim());
        user.setRole("author");
        user.setAccountStatus("normal");
        user.setRegisterTime(LocalDateTime.now());

        boolean success = userService.register(user);

        if (success) {
            response.put("success", true);
            response.put("message", "注册成功，请登录");
            response.put("data", Map.of(
                    "userId", user.getUserId(),
                    "username", user.getUsername()
            ));
        } else {
            response.put("success", false);
            response.put("message", "用户名已存在");
        }

        return response;
    }

    /**
     * 获取用户详细信息接口
     */
    @GetMapping("/api/user/info")
    @ResponseBody
    public Map<String, Object> getUserInfo(@RequestParam String username,
                                           @RequestHeader(value = "Authorization", required = false) String token) {
        Map<String, Object> response = new HashMap<>();

        // 验证token
        if (!isValidToken(token)) {
            response.put("success", false);
            response.put("message", "未登录或token无效");
            return response;
        }

        Users user = userService.getUserInfo(username);

        if (user != null) {
            // 不返回敏感信息如密码
            Map<String, Object> data = new HashMap<>();
            data.put("userId", user.getUserId());
            data.put("username", user.getUsername());
            data.put("email", user.getEmail());
            data.put("role", user.getRole());
            data.put("accountStatus", user.getAccountStatus());
            data.put("registerTime", user.getRegisterTime());

            response.put("success", true);
            response.put("data", data);
        } else {
            response.put("success", false);
            response.put("message", "用户不存在");
        }

        return response;
    }

    /**
     * 修改密码接口 - 不依赖token
     */
    /**
     * 修改密码接口 - 简化版，不依赖token，只验证原密码
     */
    @PostMapping("/api/user/update-password")
    @ResponseBody
    public Map<String, Object> updatePassword(@RequestBody Map<String, String> data) {
        Map<String, Object> response = new HashMap<>();

        String username = data.get("username");
        String oldPassword = data.get("oldPassword");
        String newPassword = data.get("newPassword");
        String confirmPassword = data.get("confirmPassword");

        System.out.println("修改密码请求：username=" + username +
                ", oldPassword=" + oldPassword +
                ", newPassword=" + newPassword);

        // 验证输入
        if (username == null || username.trim().isEmpty()) {
            response.put("success", false);
            response.put("message", "用户名不能为空");
            return response;
        }

        if (oldPassword == null || oldPassword.trim().isEmpty()) {
            response.put("success", false);
            response.put("message", "请输入当前密码");
            return response;
        }

        if (newPassword == null || newPassword.trim().isEmpty()) {
            response.put("success", false);
            response.put("message", "请输入新密码");
            return response;
        }

        if (confirmPassword == null || confirmPassword.trim().isEmpty()) {
            response.put("success", false);
            response.put("message", "请确认新密码");
            return response;
        }

        if (!newPassword.equals(confirmPassword)) {
            response.put("success", false);
            response.put("message", "两次输入的新密码不一致");
            return response;
        }

        if (newPassword.length() < 6) {
            response.put("success", false);
            response.put("message", "新密码长度不能少于6位");
            return response;
        }

        try {
            // 先获取用户信息，用于调试
            Users user = userService.getUserInfo(username);
            if (user == null) {
                System.out.println("用户不存在: " + username);
                response.put("success", false);
                response.put("message", "用户不存在");
                return response;
            }

            System.out.println("数据库中用户信息: username=" + user.getUsername() +
                    ", password=" + user.getPassword() +
                    ", password length=" + user.getPassword().length());

            // 验证原密码是否正确
            Users loginUser = userService.login(username, oldPassword);
            if (loginUser == null) {
                System.out.println("密码验证失败: 输入的密码=" + oldPassword +
                        ", 数据库密码=" + user.getPassword() +
                        ", 是否相等=" + oldPassword.equals(user.getPassword()));
                response.put("success", false);
                response.put("message", "当前密码错误");
                return response;
            }

            // 如果用户账号状态异常
            if ("banned".equals(user.getAccountStatus())) {
                response.put("success", false);
                response.put("message", "账号已被封禁，无法修改密码");
                return response;
            }

            // 修改密码
            boolean isSuccess = userService.changePassword(username, oldPassword, newPassword);

            if (isSuccess) {
                response.put("success", true);
                response.put("message", "密码修改成功！请重新登录");
            } else {
                response.put("success", false);
                response.put("message", "修改失败，请稍后重试");
            }
        } catch (RuntimeException e) {
            response.put("success", false);
            response.put("message", "验证错误: " + e.getMessage());
        }

        return response;
    }

    /**
     * 获取当前用户信息接口
     */
    @GetMapping("/api/user/current")
    @ResponseBody
    public Map<String, Object> getCurrentUser(@RequestHeader(value = "Authorization", required = false) String token) {
        Map<String, Object> response = new HashMap<>();

        if (!isValidToken(token)) {
            response.put("success", false);
            response.put("message", "未登录");
            return response;
        }

        try {
            // 解析token获取用户ID
            Long userId = getUserIdFromToken(token);
            Users user = userService.getUserById(userId);

            if (user != null) {
                Map<String, Object> data = new HashMap<>();
                data.put("userId", user.getUserId());
                data.put("username", user.getUsername());
                data.put("email", user.getEmail());
                data.put("role", user.getRole());
                data.put("accountStatus", user.getAccountStatus());

                response.put("success", true);
                response.put("data", data);
            } else {
                response.put("success", false);
                response.put("message", "用户不存在");
            }
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "token解析失败");
        }

        return response;
    }
    /**
     * 获取当前登录用户信息（通过token）
     */
    @GetMapping("/api/user/current-info")
    @ResponseBody
    public Map<String, Object> getCurrentUserInfo(@RequestHeader(value = "Authorization", required = false) String token) {
        Map<String, Object> response = new HashMap<>();

        if (token == null || token.trim().isEmpty()) {
            response.put("success", false);
            response.put("message", "未登录");
            return response;
        }

        try {
            // 使用 jwtUtils 解析 token 获取用户 ID
            Long userId = jwtUtils.getUserIdFromToken(token);
            if (userId == null) {
                response.put("success", false);
                response.put("message", "token格式错误或已过期");
                return response;
            }

            Users user = userService.getUserById(userId);

            if (user != null) {
                // 不返回敏感信息如密码
                Map<String, Object> data = new HashMap<>();
                data.put("userId", user.getUserId());
                data.put("username", user.getUsername());
                data.put("email", user.getEmail());
                data.put("role", user.getRole());
                data.put("accountStatus", user.getAccountStatus());
                data.put("registerTime", user.getRegisterTime());

                response.put("success", true);
                response.put("data", data);
            } else {
                response.put("success", false);
                response.put("message", "用户不存在");
            }

        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "获取用户信息失败: " + e.getMessage());
        }

        return response;
    }
    /**
     * 检查用户名是否已存在
     */
    @GetMapping("/api/user/check-username")
    @ResponseBody
    public Map<String, Object> checkUsername(@RequestParam String username) {
        Map<String, Object> response = new HashMap<>();

        boolean exists = userService.isUsernameExists(username);

        response.put("success", true);
        response.put("exists", exists);
        response.put("message", exists ? "用户名已存在" : "用户名可用");

        return response;
    }

    // ========== 辅助方法 ==========

    /**
     * 生成token
     */
    private String generateToken(Users user) {
        return jwtUtils.generateToken(user.getUserId(), user.getUsername(), user.getRole());
    }

    /**
     * 验证token是否有效
     */
    private boolean isValidToken(String token) {
        if (!jwtUtils.validateToken(token)) {
            return false;
        }
        Long userId = jwtUtils.getUserIdFromToken(token);
        if (userId == null) {
            return false;
        }
        try {
            Users user = userService.getUserById(userId);
            return user != null && "normal".equals(user.getAccountStatus());
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 从token中解析用户ID
     */
    private Long getUserIdFromToken(String token) {
        return jwtUtils.getUserIdFromToken(token);
    }
}