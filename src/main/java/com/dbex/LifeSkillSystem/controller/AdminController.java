package com.dbex.LifeSkillSystem.controller;

import com.dbex.LifeSkillSystem.entity.Admin;
import com.dbex.LifeSkillSystem.service.AdminService;
import com.dbex.LifeSkillSystem.security.JwtUtils;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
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
    public ResponseEntity<?> createAdmin(@RequestBody Admin admin) {
        try {
            Admin createdAdmin = adminService.createAdmin(admin);
            return ResponseEntity.ok(createResponse(true, "管理员创建成功", createdAdmin));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(createResponse(false, e.getMessage(), null));
        }
    }

    // 删除管理员
    @DeleteMapping("/delete/{adminId}")
    public ResponseEntity<?> deleteAdmin(@PathVariable Long adminId) {
        try {
            boolean result = adminService.deleteAdmin(adminId);
            if (result) {
                return ResponseEntity.ok(createResponse(true, "管理员删除成功", null));
            } else {
                return ResponseEntity.ok(createResponse(false, "管理员不存在", null));
            }
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(createResponse(false, e.getMessage(), null));
        }
    }

    // 根据ID查询管理员
    @GetMapping("/{adminId}")
    public ResponseEntity<?> getAdminById(@PathVariable Long adminId) {
        try {
            Admin admin = adminService.getAdminById(adminId);
            return ResponseEntity.ok(createResponse(true, "查询成功", admin));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(createResponse(false, e.getMessage(), null));
        }
    }

    // 查询所有管理员
    @GetMapping("/all")
    public ResponseEntity<?> getAllAdmins() {
        try {
            List<Admin> admins = adminService.getAllAdmins();
            return ResponseEntity.ok(createResponse(true, "查询成功", admins));
        } catch (RuntimeException e) {
            return ResponseEntity.internalServerError()
                    .body(createResponse(false, e.getMessage(), null));
        }
    }

    // 管理员登录
    @PostMapping("/login")
    public ResponseEntity<?> login(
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

            return ResponseEntity.ok(createResponse(true, "登录成功", data));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(createResponse(false, e.getMessage(), null));
        }
    }

    // 更新管理员信息
    @PutMapping("/update/{adminId}")
    public ResponseEntity<?> updateAdmin(
            @PathVariable Long adminId,
            @RequestBody Admin adminUpdate) {
        try {
            Admin updatedAdmin = adminService.updateAdmin(adminId, adminUpdate);
            return ResponseEntity.ok(createResponse(true, "管理员更新成功", updatedAdmin));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(createResponse(false, e.getMessage(), null));
        }
    }

    // 修改密码
    @PostMapping("/change-password/{adminId}")
    public ResponseEntity<?> changePassword(
            @PathVariable Long adminId,
            @RequestParam String oldPassword,
            @RequestParam String newPassword) {
        try {
            boolean result = adminService.changePassword(adminId, oldPassword, newPassword);
            return ResponseEntity.ok(createResponse(true, "密码修改成功", result));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(createResponse(false, e.getMessage(), null));
        }
    }

    // 测试接口
    @GetMapping("/test")
    public ResponseEntity<?> test() {
        Map<String, String> data = new HashMap<>();
        data.put("status", "ok");
        data.put("message", "Admin API 正常运行");
        return ResponseEntity.ok(createResponse(true, "测试成功", data));
    }

    // 辅助方法：创建响应对象
    private Map<String, Object> createResponse(boolean success, String message, Object data) {
        Map<String, Object> response = new HashMap<>();
        response.put("success", success);
        response.put("message", message);
        response.put("data", data);
        response.put("timestamp", System.currentTimeMillis());
        return response;
    }
}