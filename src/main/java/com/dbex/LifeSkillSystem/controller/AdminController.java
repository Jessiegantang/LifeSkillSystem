package com.dbex.LifeSkillSystem.controller;

import com.dbex.LifeSkillSystem.entity.Admin;
import com.dbex.LifeSkillSystem.service.AdminService;
import com.dbex.LifeSkillSystem.security.JwtUtils;
import com.dbex.LifeSkillSystem.common.Result;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = "*")
public class AdminController {

    @Autowired
    private AdminService adminService;

    @Autowired
    private JwtUtils jwtUtils;

    // 创建管理员
    @PostMapping("/create")
    public Result<?> createAdmin(@RequestBody Admin admin) {
        try {
            Admin createdAdmin = adminService.createAdmin(admin);
            return Result.success("管理员创建成功", createdAdmin);
        } catch (RuntimeException e) {
            return Result.error(400, e.getMessage());
        }
    }

    // 删除管理员
    @DeleteMapping("/delete/{adminId}")
    public Result<?> deleteAdmin(@PathVariable Long adminId) {
        try {
            boolean result = adminService.deleteAdmin(adminId);
            if (result) {
                return Result.success("管理员删除成功", null);
            } else {
                return Result.error(400, "管理员不存在");
            }
        } catch (RuntimeException e) {
            return Result.error(400, e.getMessage());
        }
    }

    // 根据ID查询管理员
    @GetMapping("/{adminId}")
    public Result<?> getAdminById(@PathVariable Long adminId) {
        try {
            Admin admin = adminService.getAdminById(adminId);
            return Result.success("查询成功", admin);
        } catch (RuntimeException e) {
            return Result.error(404, e.getMessage());
        }
    }

    // 查询所有管理员
    @GetMapping("/all")
    public Result<?> getAllAdmins() {
        try {
            List<Admin> admins = adminService.getAllAdmins();
            return Result.success("查询成功", admins);
        } catch (RuntimeException e) {
            return Result.error(500, e.getMessage());
        }
    }

    // 管理员登录
    @PostMapping("/login")
    public Result<?> login(
            @RequestParam String adminName,
            @RequestParam String password,
            HttpServletResponse response) {
        try {
            Admin admin = adminService.login(adminName, password);
            Map<String, Object> data = new HashMap<>();
            data.put("admin", admin);
            String token = jwtUtils.generateToken(admin.getAdminId(), admin.getAdminName(), "admin");
            data.put("token", token);

            // Set token cookie
            Cookie cookie = new Cookie("token", token);
            cookie.setPath("/");
            cookie.setMaxAge(86400); // 1 day
            response.addCookie(cookie);

            return Result.success("登录成功", data);
        } catch (RuntimeException e) {
            return Result.error(401, e.getMessage());
        }
    }

    // 更新管理员信息
    @PutMapping("/update/{adminId}")
    public Result<?> updateAdmin(
            @PathVariable Long adminId,
            @RequestBody Admin adminUpdate) {
        try {
            Admin updatedAdmin = adminService.updateAdmin(adminId, adminUpdate);
            return Result.success("管理员更新成功", updatedAdmin);
        } catch (RuntimeException e) {
            return Result.error(400, e.getMessage());
        }
    }

    // 修改密码
    @PostMapping("/change-password/{adminId}")
    public Result<?> changePassword(
            @PathVariable Long adminId,
            @RequestParam String oldPassword,
            @RequestParam String newPassword) {
        try {
            boolean result = adminService.changePassword(adminId, oldPassword, newPassword);
            return Result.success("密码修改成功", result);
        } catch (RuntimeException e) {
            return Result.error(400, e.getMessage());
        }
    }

    // 测试接口
    @GetMapping("/test")
    public Result<?> test() {
        Map<String, String> data = new HashMap<>();
        data.put("status", "ok");
        data.put("message", "Admin API 正常运行");
        return Result.success("测试成功", data);
    }
}