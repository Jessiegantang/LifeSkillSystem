package com.dbex.LifeSkillSystem.controller;

import com.dbex.LifeSkillSystem.entity.*;
import com.dbex.LifeSkillSystem.service.AdminService_new;
import com.dbex.LifeSkillSystem.security.JwtUtils;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/admin")
public class AdminController_new {

    @Autowired
    private AdminService_new adminServiceNew;

    @Autowired
    private JwtUtils jwtUtils;

    @GetMapping
    public String adminPage(Model model) {
        return "admin"; // 返回 admin.html 模板
    }

    // 管理员登录页面
    @GetMapping("/login")
    public String loginPage() {
        return "admin-login"; // 返回登录页面模板
    }

    // 管理员登录处理
    @PostMapping("/login")
    public String login(@RequestParam String adminName, 
                       @RequestParam String password, 
                       HttpServletResponse response,
                       Model model) {
        try {
            Admin admin = adminServiceNew.login(adminName, password);
            model.addAttribute("admin", admin);
            
            // Set token cookie
            String token = jwtUtils.generateToken(admin.getAdminId(), admin.getAdminName(), "admin");
            Cookie cookie = new Cookie("token", token);
            cookie.setPath("/");
            cookie.setMaxAge(86400); // 1 day
            response.addCookie(cookie);

            return "redirect:/admin/dashboard"; // 登录成功跳转到仪表板
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            return "admin-login"; // 登录失败返回登录页面
        }
    }

    // 管理员仪表板
    @GetMapping("/api/dashboard/stats")
    @ResponseBody
    public Map<String, Object> getDashboardStats() {
        return adminServiceNew.getDashboardStats();
    }

    // 内容审核列表
    @GetMapping("/content-review")
    @ResponseBody
    public List<ContentUser_view> getContentReviewbyStatus(
            @RequestParam(required = false, defaultValue = "全部内容") String status,
            @RequestParam (required = false, defaultValue = "all-content") String category
    ) {
        return adminServiceNew.getContentReviewbyStatus_con_user_view(status, category);
    }
    //内容详情
    @GetMapping("/api/content/{contentId}")
    @ResponseBody
    public ContentUser_view getContent(@PathVariable Long contentId) {
        return adminServiceNew.getConbyConID_con_user_view(contentId);
    }
    // 内容审核处理


    // 用户管理列表
    @GetMapping("/users")
    @ResponseBody
    public List<Users> getUsers() {
        return adminServiceNew.getUsers();
    }

    // 获取单个用户详情
    @GetMapping("/users/{userId}")
    @ResponseBody
    public Users getUser(@PathVariable Long userId) {
        return adminServiceNew.getUserById(userId);
    }



    // 敏感词管理列表
    @GetMapping("/sensitive-words")
    @ResponseBody
    public List<SensitiveWord> getSensitiveWords() {
        return adminServiceNew.getSensitiveWords();
    }

    // 公告管理列表
    @GetMapping("/announcements")
    @ResponseBody
    public List<Announcement> getAnnouncements() {
        return adminServiceNew.getAnnouncements();
    }

    // 获取单个公告详情
    @GetMapping("/announcements/{announcementId}")
    @ResponseBody
    public Announcement getAnnouncement(@PathVariable Long announcementId) {
        return adminServiceNew.getAnnouncementById(announcementId);
    }

    // 创作者申请列表
    @GetMapping("/creator-applications")
    @ResponseBody
    public List<CreatorApplication> getCreatorApplications(@RequestParam(required = false, defaultValue = "all") String status) {
        return adminServiceNew.getCreatorApplications(status);
    }

    // 管理员管理列表
    @GetMapping("/admins")
    @ResponseBody
    public List<Admin> getAdmins() {
        return adminServiceNew.getAdmins();
    }

    // 审核内容 - 通过或拒绝
    @PostMapping("/content/{contentId}/review")
    @ResponseBody
    public Map<String, Object> reviewContent(@PathVariable Long contentId,
                                           @RequestParam String decision,
                                           @RequestParam(required = false) Long adminId) {
        try {
            adminServiceNew.reviewContent(contentId, decision, adminId);

            // 返回成功响应
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "内容审核处理成功");
            return response;
        } catch (Exception e) {
            // 返回失败响应
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return response;
        }
    }


    // 删除内容
    @DeleteMapping("/content/{contentId}")
    @ResponseBody
    public Map<String, Object> deleteContent(@PathVariable Long contentId) {
        try {
            boolean result = adminServiceNew.deleteContent(contentId);
            Map<String, Object> response = new HashMap<>();
            response.put("success", result);
            response.put("message", "内容删除成功");
            return response;
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return response;
        }
    }

    // 添加敏感词
    @PostMapping("/sensitive-words")
    @ResponseBody
    public Map<String, Object> addSensitiveWord(@RequestBody SensitiveWord sensitiveWord) {
        try {
            // 调用服务层添加敏感词
            boolean result = adminServiceNew.addSensitiveWord(sensitiveWord);

            // 构造响应结果
            Map<String, Object> response = new HashMap<>();
            if (result) {
                response.put("success", true);
                response.put("message", "敏感词添加成功");
                response.put("data", sensitiveWord);
            } else {
                response.put("success", false);
                response.put("message", "敏感词添加失败");
            }
            return response;
        } catch (Exception e) {
            // 异常处理
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "添加敏感词时发生错误: " + e.getMessage());
            return response;
        }
    }


    // 删除敏感词
    @DeleteMapping("/sensitive-words/{wordId}")
    @ResponseBody
    public Map<String, Object> deleteSensitiveWord(@PathVariable Long wordId) {
        try {
            boolean result = adminServiceNew.deleteSensitiveWord(wordId);
            Map<String, Object> response = new HashMap<>();
            response.put("success", result);
            response.put("message", "敏感词删除成功");
            return response;
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return response;
        }
    }
    //启用/禁用敏感词
    @PostMapping("/sensitive-words/{wordId}/{nextStatus}")
    @ResponseBody
    public Map<String, Object> changeSensitiveWordStatus(@PathVariable Long wordId, @PathVariable String nextStatus) {
        try {
            boolean result = adminServiceNew.changeSensitiveWordStatus(wordId, nextStatus);
            Map<String, Object> response = new HashMap<>();
            response.put("success", result);
            response.put("message", "敏感词状态修改成功");
            return response;
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return response;
        }
    }

    // 发布公告
    @PostMapping("/announcements")
    @ResponseBody
    public Map<String, Object> createAnnouncement(@RequestBody Announcement announcement) {
        try {
            // 设置默认值
            if (announcement.getStatus() == null || announcement.getStatus().isEmpty()) {
                announcement.setStatus("发布中");
            }
            // 调用服务层创建公告
            Announcement createdAnnouncement = adminServiceNew.createAnnouncement(announcement);

            // 构造成功响应
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "公告发布成功");
            response.put("data", createdAnnouncement);
            return response;
        } catch (Exception e) {
            // 异常处理
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "公告发布失败: " + e.getMessage());
            return response;
        }
    }


    // 更新公告
    @PutMapping("/announcements/{announcementId}")
    @ResponseBody
    public Map<String, Object> updateAnnouncement(@PathVariable Long announcementId, @RequestBody Announcement announcement) {
        if (announcement.getViews()==null){
            announcement.setViews(0);
        }
        if (announcement.getStatus()==null){
            announcement.setStatus("发布中");
        }
        try {
            boolean result = adminServiceNew.updateAnnouncement(announcementId, announcement);
            Map<String, Object> response = new HashMap<>();
            response.put("success", result);
            if (result) {
                response.put("message", "公告更新成功");
            } else {
                response.put("message", "公告更新失败");
            }
            return response;
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return response;
        }
    }

    // 删除公告
    @DeleteMapping("/announcements/{announcementId}")
    @ResponseBody
    public boolean deleteAnnouncement(@PathVariable Long announcementId) {
        return adminServiceNew.deleteAnnouncement(announcementId);
    }
    //统计数据加载
//    @GetMapping("/api/statistic/stats")
//    @ResponseBody
//    puclic List<Statistic> getStatistics() {
//        return null;
//    }

    // 处理创作者申请
    @PostMapping("/creator-applications/{applicationId}/{decision}")
    @ResponseBody
    public Map<String, Object> processCreatorApplication(@PathVariable Long applicationId,
                                           @PathVariable String decision) {
        try {
            adminServiceNew.processCreatorApplication(applicationId, decision);

            // 创建成功响应
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "创作者申请处理成功");
            return response;
        } catch (Exception e) {
            // 创建失败响应
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return response;
        }
    }

    // 添加管理员
    @PostMapping("/admins")
    @ResponseBody
    public Map<String, Object> createAdmin(@RequestBody Admin admin) {
        try {
            // 调用服务层创建管理员
            Admin createdAdmin = adminServiceNew.createAdmin(admin);

            // 构造成功响应
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "管理员添加成功");
            response.put("data", createdAdmin);
            return response;
        } catch (Exception e) {
            // 异常处理
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "管理员添加失败: " + e.getMessage());
            return response;
        }
    }

    // 获取单个管理员详情
    @GetMapping("/admins/{adminId}")
    @ResponseBody
    public Admin getAdmin(@PathVariable Long adminId) {
        return adminServiceNew.getAdminById(adminId);
    }

    // 删除管理员
    @DeleteMapping("/admins/{adminId}")
    @ResponseBody
    public boolean deleteAdmin(@PathVariable Long adminId) {
        return adminServiceNew.deleteAdmin(adminId);
    }

    // 封禁/解封用户
    @PostMapping("/users/{userId}/status")
    @ResponseBody
    public Map<String, Object> changeUserStatus(@PathVariable Long userId, @RequestParam String status) {
        try {
            boolean result = adminServiceNew.changeUserStatus(userId, status);
            Map<String, Object> response = new HashMap<>();
            response.put("success", result);
            response.put("message", "用户状态修改成功");
            return response;
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return response;
        }
    }
}