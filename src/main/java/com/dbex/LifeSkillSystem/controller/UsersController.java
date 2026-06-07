package com.dbex.LifeSkillSystem.controller;

import com.dbex.LifeSkillSystem.entity.Users;
import com.dbex.LifeSkillSystem.service.UsersService;
import com.dbex.LifeSkillSystem.security.JwtUtils;
import com.dbex.LifeSkillSystem.common.Result;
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
     * 用户登录 API
     */
    @PostMapping("/api/login")
    @ResponseBody
    public Result<?> login(@RequestBody Map<String, String> loginData, HttpServletResponse response) {
        String username = loginData.get("username");
        String password = loginData.get("password");

        if (username == null || password == null ||
                username.trim().isEmpty() || password.trim().isEmpty()) {
            return Result.error(400, "用户名和密码不能为空");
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

                return Result.success("登录成功", data);
            } else {
                return Result.error(400, "用户名或密码错误");
            }
        } catch (RuntimeException e) {
            return Result.error(500, e.getMessage());
        }
    }

    /**
     * 用户注册 API
     */
    @PostMapping("/api/register")
    @ResponseBody
    public Result<?> register(@RequestBody Map<String, String> registerData) {
        String username = registerData.get("username");
        String password = registerData.get("password");
        String email = registerData.get("email");
        String confirmPassword = registerData.get("confirmPassword");

        // 验证逻辑
        if (username == null || username.trim().isEmpty()) {
            return Result.error(400, "用户名不能为空");
        }

        if (password == null || password.trim().isEmpty()) {
            return Result.error(400, "密码不能为空");
        }

        if (email == null || email.trim().isEmpty()) {
            return Result.error(400, "邮箱不能为空");
        }

        if (!password.equals(confirmPassword)) {
            return Result.error(400, "两次输入的密码不一致");
        }

        if (password.length() < 6) {
            return Result.error(400, "密码长度不能少于6位");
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
            return Result.success("注册成功，请登录", Map.of(
                    "userId", user.getUserId(),
                    "username", user.getUsername()
            ));
        } else {
            return Result.error(400, "用户名已存在");
        }
    }

    /**
     * 获取用户详细信息接口
     */
    @GetMapping("/api/user/info")
    @ResponseBody
    public Result<?> getUserInfo(@RequestParam String username,
                                           @RequestHeader(value = "Authorization", required = false) String token) {
        // 验证token
        if (!isValidToken(token)) {
            return Result.error(401, "未登录或token无效");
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

            return Result.success("查询成功", data);
        } else {
            return Result.error(404, "用户不存在");
        }
    }

    /**
     * 修改密码接口
     */
    @PostMapping("/api/user/update-password")
    @ResponseBody
    public Result<?> updatePassword(@RequestBody Map<String, String> data) {
        String username = data.get("username");
        String oldPassword = data.get("oldPassword");
        String newPassword = data.get("newPassword");
        String confirmPassword = data.get("confirmPassword");

        System.out.println("修改密码请求：username=" + username +
                ", oldPassword=" + oldPassword +
                ", newPassword=" + newPassword);

        // 验证输入
        if (username == null || username.trim().isEmpty()) {
            return Result.error(400, "用户名不能为空");
        }

        if (oldPassword == null || oldPassword.trim().isEmpty()) {
            return Result.error(400, "请输入当前密码");
        }

        if (newPassword == null || newPassword.trim().isEmpty()) {
            return Result.error(400, "请输入新密码");
        }

        if (confirmPassword == null || confirmPassword.trim().isEmpty()) {
            return Result.error(400, "请确认新密码");
        }

        if (!newPassword.equals(confirmPassword)) {
            return Result.error(400, "两次输入的新密码不一致");
        }

        if (newPassword.length() < 6) {
            return Result.error(400, "新密码长度不能少于6位");
        }

        try {
            // 先获取用户信息，用于调试
            Users user = userService.getUserInfo(username);
            if (user == null) {
                System.out.println("用户不存在: " + username);
                return Result.error(404, "用户不存在");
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
                return Result.error(400, "当前密码错误");
            }

            // 如果用户账号状态异常
            if ("banned".equals(user.getAccountStatus())) {
                return Result.error(403, "账号已被封禁，无法修改密码");
            }

            // 修改密码
            boolean isSuccess = userService.changePassword(username, oldPassword, newPassword);

            if (isSuccess) {
                return Result.success("密码修改成功！请重新登录", null);
            } else {
                return Result.error(400, "修改失败，请稍后重试");
            }
        } catch (RuntimeException e) {
            return Result.error(500, "验证错误: " + e.getMessage());
        }
    }

    /**
     * 获取当前用户信息接口
     */
    @GetMapping("/api/user/current")
    @ResponseBody
    public Result<?> getCurrentUser(@RequestHeader(value = "Authorization", required = false) String token) {
        if (!isValidToken(token)) {
            return Result.error(401, "未登录");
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

                return Result.success("查询成功", data);
            } else {
                return Result.error(404, "用户不存在");
            }
        } catch (Exception e) {
            return Result.error(500, "token解析失败");
        }
    }

    /**
     * 获取当前登录用户信息（通过token）
     */
    @GetMapping("/api/user/current-info")
    @ResponseBody
    public Result<?> getCurrentUserInfo(@RequestHeader(value = "Authorization", required = false) String token) {
        if (token == null || token.trim().isEmpty()) {
            return Result.error(401, "未登录");
        }

        try {
            // 使用 jwtUtils 解析 token 获取用户 ID
            Long userId = jwtUtils.getUserIdFromToken(token);
            if (userId == null) {
                return Result.error(401, "token格式错误或已过期");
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

                return Result.success("查询成功", data);
            } else {
                return Result.error(404, "用户不存在");
            }

        } catch (Exception e) {
            return Result.error(500, "获取用户信息失败: " + e.getMessage());
        }
    }

    /**
     * 检查用户名是否已存在
     */
    @GetMapping("/api/user/check-username")
    @ResponseBody
    public Result<?> checkUsername(@RequestParam String username) {
        boolean exists = userService.isUsernameExists(username);
        Map<String, Object> data = Map.of("exists", exists);
        return Result.success(exists ? "用户名已存在" : "用户名可用", data);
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